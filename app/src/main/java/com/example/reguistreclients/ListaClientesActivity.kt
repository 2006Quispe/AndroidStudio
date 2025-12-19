package com.example.reguistreclients

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class ListaClientesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_clientes)

        val txtClientes = findViewById<TextView>(R.id.txtClientes)
        val db = FirebaseFirestore.getInstance()

        db.collection("clientes")
            .get()
            .addOnSuccessListener { result ->
                val builder = StringBuilder()
                for (doc in result) {
                    val cliente = doc.toObject(Cliente::class.java)
                    builder.append(
                        "Nombre: ${cliente.nombre}\n" +
                                "Teléfono: ${cliente.telefono}\n" +
                                "Dirección: ${cliente.direccion}\n" +
                                "Correo: ${cliente.correo}\n\n"
                    )
                }
                txtClientes.text = builder.toString()
            }
    }
}
