package com.creations.gamebooster

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import android.window.OnBackInvokedDispatcher

class UltraBoostActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ultra_boost)

//        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
//            finish()
//        }
                findViewById<Button>(R.id.btnBoostNow).setOnClickListener {
                    startActivity(Intent(this, GfxToolActivity::class.java))
                    finish()
        }
    }


    override fun getOnBackInvokedDispatcher(): OnBackInvokedDispatcher {
        return super.getOnBackInvokedDispatcher()
    }
}
