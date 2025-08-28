package com.example.ginxav

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val dot1: View = findViewById(R.id.dot1)
        val dot2: View = findViewById(R.id.dot2)
        val dot3: View = findViewById(R.id.dot3)

        startDotAnimation(dot1, 0L)
        startDotAnimation(dot2, 300L)
        startDotAnimation(dot3, 600L)

        Handler(Looper.getMainLooper()).postDelayed({
            val currentUser = FirebaseAuth.getInstance().currentUser

            val nextActivityIntent = if (currentUser != null) {
                // Se já existe usuário logado, vai para o Menu
                Intent(this, Menu_Activity::class.java)
            } else {
                // Caso contrário, vai para o Login
                Intent(this, LoginActivity::class.java)
            }

            startActivity(nextActivityIntent)
            finish()
        }, 3000L) // Delay de 3 segundos
    }

    private fun startDotAnimation(dot: View, delay: Long) {
        val anim = ObjectAnimator.ofFloat(dot, "alpha", 0f, 1f)
        anim.duration = 600L
        anim.repeatMode = ValueAnimator.REVERSE
        anim.repeatCount = ValueAnimator.INFINITE
        anim.startDelay = delay
        anim.start()
    }
}
