package com.example.reguistreclients

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    override fun onStart() {
        super.onStart()

        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoogle = findViewById<Button>(R.id.btnGoogle)

        // Login normal con email y contraseña
        btnLogin.setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    startActivity(Intent(this, MenuActivity::class.java))
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error al iniciar sesión: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }

        // 🔐 Configuración de Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        val googleSignInClient = GoogleSignIn.getClient(this, gso)

        val launcher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            Log.d("GoogleSignIn", "Result code: ${result.resultCode}")
            Log.d("GoogleSignIn", "Intent data: ${result.data}")
            
            if (result.data == null) {
                Toast.makeText(this, "Error: No se recibieron datos de Google", Toast.LENGTH_LONG).show()
                return@registerForActivityResult
            }
            
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            
            task.addOnCompleteListener { completedTask ->
                if (completedTask.isSuccessful) {
                    try {
                        val account = completedTask.result
                        val idToken = account.idToken
                        
                        Log.d("GoogleSignIn", "Account email: ${account.email}")
                        Log.d("GoogleSignIn", "ID Token: ${if (idToken != null) "Presente" else "NULL"}")
                        
                        if (idToken != null) {
                            val credential = GoogleAuthProvider.getCredential(idToken, null)
                            
                            auth.signInWithCredential(credential)
                                .addOnSuccessListener {
                                    Log.d("GoogleSignIn", "Autenticación exitosa con Firebase")
                                    startActivity(Intent(this, MenuActivity::class.java))
                                    finish()
                                }
                                .addOnFailureListener { e ->
                                    Log.e("GoogleSignIn", "Error Firebase: ${e.message}", e)
                                    Toast.makeText(this, "Error al autenticar con Firebase: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                        } else {
                            Log.e("GoogleSignIn", "ID Token es null")
                            Toast.makeText(this, "Error: ID Token es null. Verifica la configuración de Google Sign-In", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Log.e("GoogleSignIn", "Error al obtener cuenta: ${e.message}", e)
                        Toast.makeText(this, "Error al obtener cuenta Google: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                } else {
                    val exception = completedTask.exception
                    Log.e("GoogleSignIn", "Error en la tarea: ${exception?.message}", exception)
                    
                    when (exception) {
                        is ApiException -> {
                            val errorCode = exception.statusCode
                            Log.e("GoogleSignIn", "Código de error API: $errorCode")
                            when (errorCode) {
                                10 -> Toast.makeText(this, "Error: La aplicación no está configurada correctamente. Verifica el SHA-1 en Firebase Console", Toast.LENGTH_LONG).show()
                                12501 -> Toast.makeText(this, "El usuario canceló el inicio de sesión", Toast.LENGTH_SHORT).show()
                                7 -> Toast.makeText(this, "Error de red. Verifica tu conexión a internet", Toast.LENGTH_SHORT).show()
                                else -> Toast.makeText(this, "Error de Google Sign-In (Código: $errorCode): ${exception.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                        else -> {
                            if (result.resultCode == RESULT_CANCELED) {
                                Toast.makeText(this, "Cancelado por el usuario", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this, "Error: ${exception?.message ?: "Error desconocido"}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            }
        }

        btnGoogle.setOnClickListener {
            launcher.launch(googleSignInClient.signInIntent)
        }
    }
}
