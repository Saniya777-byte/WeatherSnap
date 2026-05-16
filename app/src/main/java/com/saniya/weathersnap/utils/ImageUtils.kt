package com.saniya.weathersnap.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.util.Log
import java.io.File
import java.io.FileOutputStream

object ImageUtils {
    fun compressImage(context: Context, file: File): File {
        return try {
            val originalBitmap = BitmapFactory.decodeFile(file.absolutePath)
            if (originalBitmap == null) {
                Log.e("ImageUtils", "Failed to decode bitmap")
                return file
            }

            // Handle EXIF rotation
            val rotatedBitmap = rotateImageIfRequired(originalBitmap, file.absolutePath)
            
            val compressedFile = File(context.cacheDir, "compressed_${file.name}")
            val out = FileOutputStream(compressedFile)
            rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 50, out)
            out.flush()
            out.close()
            
            // Recycle bitmaps to free memory
            if (rotatedBitmap != originalBitmap) {
                rotatedBitmap.recycle()
            }
            originalBitmap.recycle()
            
            compressedFile
        } catch (e: Exception) {
            Log.e("ImageUtils", "Compression error", e)
            file
        }
    }

    private fun rotateImageIfRequired(img: Bitmap, path: String): Bitmap {
        val ei = ExifInterface(path)
        val orientation = ei.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotateImage(img, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateImage(img, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateImage(img, 270f)
            else -> img
        }
    }

    private fun rotateImage(img: Bitmap, degree: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(degree)
        val rotatedImg = Bitmap.createBitmap(img, 0, 0, img.width, img.height, matrix, true)
        return rotatedImg
    }
}
