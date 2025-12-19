package com.example.reguistreclients

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class RegistrarClienteActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registrar_cliente)

        val edtNombre = findViewById<EditText>(R.id.edtNombre)
        val edtTelefono = findViewById<EditText>(R.id.edtTelefono)
        val edtDireccion = findViewById<EditText>(R.id.edtDireccion)
        val edtCorreo = findViewById<EditText>(R.id.edtCorreo)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)

        val db = FirebaseFirestore.getInstance()

        btnGuardar.setOnClickListener {
            val cliente = Cliente(
                edtNombre.text.toString(),
                edtTelefono.text.toString(),
                edtDireccion.text.toString(),
                edtCorreo.text.toString()
            )

            db.collection("clientes")
                .add(cliente)
                .addOnSuccessListener {
                    Toast.makeText(this, "Cliente registrado", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
