package com.onlineaiapps.offline

import android.app.Activity
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.widget.*
import java.io.OutputStream

class MainActivity : Activity() {
    private var source: Bitmap? = null
    private var output: Bitmap? = null
    private lateinit var preview: ImageView
    private lateinit var status: TextView
    private val pick = 100
    private val save = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 20)
            setBackgroundColor(Color.rgb(16,24,39))
        }
        val title = TextView(this).apply {
            text = "OnlineAIApps\nOFFLINE IMAGE ENHANCER"
            textSize = 23f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }
        root.addView(title)
        val open = Button(this).apply { text = "Open image"; setOnClickListener { openImage() } }
        val enhance = Button(this).apply { text = "Enhance image"; setOnClickListener { enhanceImage() } }
        val saveBtn = Button(this).apply { text = "Save result"; setOnClickListener { saveImage() } }
        root.addView(open); root.addView(enhance); root.addView(saveBtn)
        preview = ImageView(this).apply { adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER }
        root.addView(preview, LinearLayout.LayoutParams(-1, 0, 1f))
        status = TextView(this).apply {
            text = "Works on this device. No website or internet required."
            textSize = 13f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }
        root.addView(status)
        setContentView(root)
    }
    private fun openImage() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type = "image/*"; addCategory(Intent.CATEGORY_OPENABLE) }
        startActivityForResult(i, pick)
    }
    private fun enhanceImage() {
        val bmp = source ?: run { status.text = "Please open an image first."; return }
        val out = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
        val cm = ColorMatrix().apply { setSaturation(1.12f) }
        val contrast = 1.12f; val translate = (-0.5f * contrast + 0.5f) * 255f + 5f
        val matrix = ColorMatrix(floatArrayOf(
            contrast,0f,0f,0f,translate, 0f,contrast,0f,0f,translate,
            0f,0f,contrast,0f,translate, 0f,0f,0f,1f,0f
        ))
        cm.postConcat(matrix)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { colorFilter = ColorMatrixColorFilter(cm) }
        canvas.drawBitmap(bmp, 0f, 0f, paint)
        output = out; preview.setImageBitmap(out); status.text = "Enhanced locally — no network used."
    }
    private fun saveImage() {
        if (output == null) { status.text = "Enhance an image first."; return }
        val i = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type = "image/jpeg"; putExtra(Intent.EXTRA_TITLE, "enhanced-image.jpg")
        }
        startActivityForResult(i, save)
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK || data?.data == null) return
        val uri = data.data!!
        if (requestCode == pick) {
            contentResolver.openInputStream(uri)?.use { source = BitmapFactory.decodeStream(it); output = null; preview.setImageBitmap(source); status.text = "Image loaded." }
        } else if (requestCode == save) {
            contentResolver.openOutputStream(uri)?.use { output?.compress(Bitmap.CompressFormat.JPEG, 95, it) }
            status.text = "Image saved."
        }
    }
}

