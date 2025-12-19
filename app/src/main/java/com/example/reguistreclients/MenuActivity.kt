package com.example.reguistreclients

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val btnListar = findViewById<Button>(R.id.btnListar)
        val btnSalir = findViewById<Button>(R.id.btnSalir)

        btnRegistrar.setOnClickListener {
            startActivity(Intent(this, RegistrarClienteActivity::class.java))
        }

        btnListar.setOnClickListener {
            startActivity(Intent(this, ListaClientesActivity::class.java))
        }

        btnSalir.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
