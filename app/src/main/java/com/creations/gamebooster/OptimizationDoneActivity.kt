package com.creations.gamebooster

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class OptimizationDoneActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_optimization_done)

        findViewById<Button>(R.id.btn_done).setOnClickListener {
            finish()
        }
    }
}