package com.dotcreations.gamebooster

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class OptimizeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_optimize)

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        // Redirect to the real optimizing flow
        startActivity(Intent(this, OptimizingActivity::class.java))
        finish()
    }
}
