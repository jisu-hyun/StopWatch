package com.example.stopwatch

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // StopWatchFragment
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, StopWatchFragment())
                .commit()
        }

        // Builder
        findViewById<Button>(R.id.btnBuilder).setOnClickListener {
            val currentFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
            if (currentFragment !is CoroutineBuilderFragment) {
                // 현재 프래그먼트가 CoroutineBuilderFragment가 아닐 때만 교체
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, CoroutineBuilderFragment())
                    .addToBackStack(null) // 이전 프래그먼트를 백스택에 추가
                    .commit()
            }
        }

        // Channel
        findViewById<Button>(R.id.btnChannel).setOnClickListener {
            val currentFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
            if (currentFragment !is ChannelFragment) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, ChannelFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }

        // Flow
        findViewById<Button>(R.id.btnFlow).setOnClickListener {
            val currentFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
            if (currentFragment !is FlowFragment) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, FlowFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }


    }
}
