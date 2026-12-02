package com.gnazkycleaner.utils

import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.os.Build
import com.gnazkycleaner.model.*
import java.io.File
import java.security.MessageDigest
import kotlin.math.roundToInt

object StorageUtils {

    fun getStorageInfo(): StorageInfo {
        val root = Environment.getExternalStorageDirectory()
        val stat = StatFs(root.path)
        val totalBytes = stat.blockCountLong * stat.blockSizeLong
        val freeBytes = stat.availableBlocksLong * stat.blockSizeLong
        val usedBytes = totalBytes - freeBytes
        val usedPercent = if (totalBytes > 0) (usedBytes.toFloat() / totalBytes) * 100f else 0f
        return StorageInfo(totalBytes, freeBytes, usedBytes, usedPercent)
    }

    fun scanJunkFiles(context: Context): List<JunkFile> {
        val files = mutableListOf<JunkFile>()

        // 1. App-owned cache directories (always accessible)
        val appCacheDirs = listOf(
            context.cacheDir,
            context.externalCacheDir,
            context.codeCacheDir
        ).filterNotNull().filter { it.exists() && it.isDirectory }
        for (dir in appCacheDirs) {
            collectCacheFiles(dir, files, "app_cache")
        }

        // 2. System cache directories (accessible on Android 11+ with MANAGE_EXTERNAL_STORAGE)
        // Only attempt if we have broad storage access
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val systemCacheDirs = listOf(
                Environment.getExternalStorageDirectory().let { File(it, "Android/data") },  // Other app caches (read-only without root)
            ).filter { it.exists() && it.isDirectory }
            for (dir in systemCacheDirs) {
                collectCacheFiles(dir, files, "system_cache", maxDepth = 3)
            }
        }

        // 3. Temporary directories (broadly accessible)
        val tempDirs = listOf(
            File("/data/local/tmp"),
            File("/cache"),
            Environment.getExternalStorageDirectory().let { File(it, "Download") },  // Download folder often has temp files
        ).filter { it.exists() && it.isDirectory }
        for (dir in tempDirs) {
            collectCacheFiles(dir, files, "temp", maxDepth = 2)
        }

        return files.sortedByDescending { it.sizeBytes }
    }

    private fun collectCacheFiles(
        dir: File,
        out: MutableList<JunkFile>,
        type: String,
        maxDepth: Int = 5,
        currentDepth: Int = 0
    ) {
        if (currentDepth > maxDepth) return
        try {
            if (!dir.exists() || !dir.isDirectory || !dir.canRead()) return
            val list = dir.listFiles() ?: return
            for (f in list) {
                if (f.isDirectory) {
                    collectCacheFiles(f, out, type, maxDepth, currentDepth + 1)
                } else if (f.isFile && f.canRead() && f.length() > 0) {
                    // Skip personal media files - only target cache/temp patterns
                    val name = f.name.lowercase()
                    val isCacheOrTemp = name.endsWith(".tmp") || name.endsWith(".temp") ||
                        name.startsWith("cache") || name.contains("cache") ||
                        name.startsWith("temp") || name.endsWith(".log") ||
                        name.endsWith(".apk") && name.contains("temp") ||
                        name.endsWith(".bak") || name.endsWith(".old")

                    // Only include if it looks like cache/temp OR we're in a known cache directory
                    val parentName = f.parentFile?.name?.lowercase() ?: ""
                    val inCacheDir = parentName.contains("cache") || parentName.contains("temp") || parentName.contains("tmp")

                    if (isCacheOrTemp || inCacheDir) {
                        out.add(JunkFile(f.absolutePath, f.length(), type))
                    }
                }
            }
        } catch (e: Exception) {
            // skip inaccessible dirs
        }
    }

    private fun getScanRoots(): List<File> {
        return listOf(
            Environment.getExternalStorageDirectory(),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
        ).filter { it.exists() && it.isDirectory && it.canRead() }
    }

    fun scanLargeFiles(): List<LargeFileInfo> {
        val files = mutableListOf<LargeFileInfo>()
        val roots = getScanRoots()
        for (root in roots) {
            collectLargeFiles(root, files, 0)
        }
        return files.sortedByDescending { it.size }.take(100)
    }

    private fun collectLargeFiles(dir: File, out: MutableList<LargeFileInfo>, depth: Int) {
        if (depth > 4) return
        try {
            val list = dir.listFiles() ?: return
            for (f in list) {
                if (f.isDirectory) {
                    collectLargeFiles(f, out, depth + 1)
                } else if (f.isFile && f.canRead() && f.length() > 1024 * 1024) { // > 1MB
                    out.add(LargeFileInfo(f.absolutePath, f.length()))
                }
            }
        } catch (e: Exception) { /* skip */ }
    }

    fun scanDuplicateFiles(): List<DuplicateFile> {
        val hashToFiles = mutableMapOf<String, MutableList<String>>()
        val roots = getScanRoots()

        for (root in roots) {
            collectFilesForHashing(root, hashToFiles, 0)
        }

        return hashToFiles
            .filter { it.value.size > 1 }
            .map { (hash, files) ->
                DuplicateFile(hash, files.sorted())
            }
            .sortedByDescending { it.files.size }
    }

    private fun collectFilesForHashing(dir: File, hashToFiles: MutableMap<String, MutableList<String>>, depth: Int) {
        if (depth > 4) return
        try {
            val list = dir.listFiles() ?: return
            for (f in list) {
                if (f.isDirectory) {
                    collectFilesForHashing(f, hashToFiles, depth + 1)
                } else if (f.isFile && f.canRead() && f.length() > 1024 * 1024) { // > 1MB
                    try {
                        val hash = computeFileHash(f.absolutePath)
                        hashToFiles.getOrPut(hash) { mutableListOf() }.add(f.absolutePath)
                    } catch (e: Exception) {
                        // skip files that can't be hashed
                    }
                }
            }
        } catch (e: Exception) {
            // skip inaccessible dirs
        }
    }

    private fun computeFileHash(path: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        File(path).inputStream().use { input ->
            val buffer = ByteArray(8192)
            var read: Int
            while (input.read(buffer).also { read = it } != -1) {
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun deleteFiles(files: List<LargeFileInfo>): CleaningResult {
        var deleted = 0
        var freed = 0L
        val start = System.currentTimeMillis()
        for (f in files) {
            val file = File(f.path)
            if (file.exists() && file.delete()) {
                deleted++
                freed += f.size
            }
        }
        return CleaningResult(deleted, freed, System.currentTimeMillis() - start)
    }

}