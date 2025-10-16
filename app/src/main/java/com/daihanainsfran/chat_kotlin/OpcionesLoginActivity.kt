package com.daihanainsfran.chat_kotlin

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.daihanainsfran.chat_kotlin.databinding.ActivityOpcionesLoginBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase

class OpcionesLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOpcionesLoginBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var progressDialog: ProgressDialog
    private lateinit var mGoogleSignInClient: GoogleSignInClient

    companion object {
        private const val TAG = "GoogleSignIn"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOpcionesLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()

        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Espere por favor")
        progressDialog.setCanceledOnTouchOutside(false)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso)

        Log.d(TAG, "Web Client ID: ${getString(R.string.default_web_client_id)}")

        comprobarSesion()

        binding.opcionEmail.setOnClickListener {
            startActivity(Intent(this, LoginEmailActivity::class.java))
        }

        binding.opcionalGoogle.setOnClickListener {
            iniciarGoogle()
        }
    }

    private fun iniciarGoogle() {
        Log.d(TAG, "=== Iniciando proceso de Google Sign In ===")
        val googleSignInIntent = mGoogleSignInClient.signInIntent
        googleSignInARL.launch(googleSignInIntent)
    }

    private val googleSignInARL = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()) { resultado ->

        Log.d(TAG, "=== Resultado recibido ===")
        Log.d(TAG, "Result Code: ${resultado.resultCode}")
        Log.d(TAG, "RESULT_OK: $RESULT_OK")

        if (resultado.resultCode == RESULT_OK) {
            val data = resultado.data
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)

            try {
                val cuenta = task.getResult(ApiException::class.java)
                Log.d(TAG, "✅ Cuenta obtenida exitosamente")
                Log.d(TAG, "Email: ${cuenta.email}")
                Log.d(TAG, "Display Name: ${cuenta.displayName}")
                Log.d(TAG, "ID Token presente: ${cuenta.idToken != null}")

                autenticarCuentaGoogle(cuenta.idToken)
            } catch (e: ApiException) {
                Log.e(TAG, "❌ ApiException al obtener cuenta")
                Log.e(TAG, "Status Code: ${e.statusCode}")
                Log.e(TAG, "Status Message: ${e.statusMessage}")
                Log.e(TAG, "Message: ${e.message}")

                Toast.makeText(
                    this,
                    "Error: ${e.statusCode} - ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Log.e(TAG, "❌ Exception inesperada", e)
                Toast.makeText(
                    this,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }

        } else {
            Log.w(TAG, "⚠️ Sign In cancelado o falló")
            Toast.makeText(
                this,
                "Cancelado",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun autenticarCuentaGoogle(idToken: String?) {
        Log.d(TAG, "=== Autenticando con Firebase ===")
        Log.d(TAG, "ID Token es null: ${idToken == null}")

        if (idToken == null) {
            Log.e(TAG, "❌ ID Token es null, no se puede autenticar")
            Toast.makeText(this, "Error: No se pudo obtener el token", Toast.LENGTH_LONG).show()
            return
        }

        progressDialog.setMessage("Autenticando...")
        progressDialog.show()

        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential)
            .addOnSuccessListener { authResultado ->
                Log.d(TAG, "✅ Autenticación con Firebase exitosa")
                Log.d(TAG, "UID: ${authResultado.user?.uid}")
                Log.d(TAG, "Es nuevo usuario: ${authResultado.additionalUserInfo?.isNewUser}")

                if (authResultado.additionalUserInfo!!.isNewUser) {
                    actualizarInfoUsuario()
                } else {
                    progressDialog.dismiss()
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Log.e(TAG, "❌ Error al autenticar con Firebase", e)
                Toast.makeText(
                    this,
                    "Error de autenticación: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun actualizarInfoUsuario() {
        Log.d(TAG, "=== Guardando información del usuario ===")
        progressDialog.setMessage("Guardando información")

        val uidU = firebaseAuth.uid
        val nombresU = firebaseAuth.currentUser!!.displayName
        val emailU = firebaseAuth.currentUser!!.email
        val tiempoR = Constantes.obtenerTiempoD()

        Log.d(TAG, "UID: $uidU")
        Log.d(TAG, "Nombres: $nombresU")
        Log.d(TAG, "Email: $emailU")

        val datosUsuarios = HashMap<String, Any>()
        datosUsuarios["uid"] = "$uidU"
        datosUsuarios["nombres"] = "$nombresU"
        datosUsuarios["email"] = "$emailU"
        datosUsuarios["tiempoR"] = tiempoR
        datosUsuarios["proveedor"] = "Google"
        datosUsuarios["estado"] = "Online"

        val reference = FirebaseDatabase.getInstance().getReference("Usuario")
        reference.child(uidU!!)
            .setValue(datosUsuarios)
            .addOnSuccessListener {
                progressDialog.dismiss()
                Log.d(TAG, "✅ Información guardada exitosamente")
                startActivity(Intent(applicationContext, MainActivity::class.java))
                finishAffinity()
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Log.e(TAG, "❌ Error al guardar información", e)
                Toast.makeText(
                    this,
                    "Falló la creación de la cuenta debido a ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun comprobarSesion() {
        if (firebaseAuth.currentUser != null) {
            Log.d(TAG, "Usuario ya tiene sesión activa")
            startActivity(Intent(this, MainActivity::class.java))
            finishAffinity()
        }
    }
}