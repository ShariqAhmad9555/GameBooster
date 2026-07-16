package com.creations.gamebooster

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView

class OptimizeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_optimize)

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }
    }
}
