package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object FoodPhotoHelper {
    private val bitmapCache = object : LruCache<String, ImageBitmap>(32) {}

    @DrawableRes
    fun defaultDrawableForDish(dishName: String): Int {
        val lower = dishName.trim().lowercase(Locale.ROOT)
        return when {
            lower.contains("egg") || lower.contains("roll") || lower.contains("kathi") || lower.contains("wrap") ->
                R.drawable.img_food_egg_roll
            lower.contains("paneer") || lower.contains("tikka") || lower.contains("tandoor") || lower.contains("kebab") ->
                R.drawable.img_food_paneer_tikka
            lower.contains("biryani") || lower.contains("pulao") || lower.contains("rice") ->
                R.drawable.img_food_veg_biryani
            else -> R.drawable.img_food_special_platter
        }
    }

    suspend fun copyPickedImageToInternalStorage(
        context: Context,
        uri: Uri,
        prefix: String
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }

            val maxDim = 960
            var sampleSize = 1
            while (
                (bounds.outWidth / sampleSize) > maxDim * 2 ||
                (bounds.outHeight / sampleSize) > maxDim * 2
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val scaled = scaleDownIfNeeded(decoded, maxDim)
            val dir = File(context.filesDir, "srgo_photos").apply { mkdirs() }
            val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, fos)
            }
            if (scaled !== decoded) {
                decoded.recycle()
            }
            scaled.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun loadCustomBitmap(path: String): ImageBitmap? {
        val clean = path.trim()
        if (clean.isEmpty()) return null
        bitmapCache.get(clean)?.let { return it }

        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(clean)
                if (!file.exists()) return@runCatching null
                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
            }.getOrNull()
        }
        if (loaded != null) {
            bitmapCache.put(clean, loaded)
        }
        return loaded
    }

    private fun scaleDownIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }
}

@Composable
fun FoodDishImage(
    dishName: String,
    imagePath: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = dishName
) {
    val customBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = imagePath) {
        value = if (imagePath.isNotBlank()) FoodPhotoHelper.loadCustomBitmap(imagePath) else null
    }

    val loaded = customBitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = FoodPhotoHelper.defaultDrawableForDish(dishName)),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun RestaurantBannerImage(
    restaurantName: String,
    photoPath: String,
    modifier: Modifier = Modifier
) {
    val customBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = photoPath) {
        value = if (photoPath.isNotBlank()) FoodPhotoHelper.loadCustomBitmap(photoPath) else null
    }

    val loaded = customBitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = "$restaurantName photo",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.img_restaurant_banner),
            contentDescription = "$restaurantName photo",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}
