package com.daihanainsfran.chat_kotlin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.daihanainsfran.chat_kotlin.Fragmentos.FragmentChats
import com.daihanainsfran.chat_kotlin.Fragmentos.FragmentPerfil
import com.daihanainsfran.chat_kotlin.Fragmentos.FragmentUsuario
import com.daihanainsfran.chat_kotlin.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        if(firebaseAuth.currentUser == null){
            irOpcionesLogin()
        }

        // Fragmento por defecto
        verFragmentoPerfil()

        binding.bottomNV.setOnItemSelectedListener { item ->
            when(item.itemId){
                R.id.item_perfil -> {
                    // Visualizar el fragmento perfil
                    verFragmentoPerfil()
                    true
                }

                R.id.item_usuario -> {
                    // Visualizar el fragmento Usuario
                    verFragmentoUsuario()
                    true
                }

                R.id.item_chats -> {
                    // Visualizar el fragmento Chats
                    verFragmentoChats()
                    true
                }

                else -> false
            }
        }
    }

    private fun irOpcionesLogin() {
        startActivity(Intent(this, OpcionesLoginActivity::class.java))
        finish()
    }

    private fun verFragmentoPerfil(){
        binding.tvTitulo.text = "Perfil"
        val fragment = FragmentPerfil()
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(binding.fragmentoFL.id, fragment, "Fragment Perfil")
        fragmentTransaction.commit()
    }

    private fun verFragmentoUsuario(){
        binding.tvTitulo.text = "Usuarios"
        val fragment = FragmentUsuario()

        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(binding.fragmentoFL.id, fragment, "Fragment Usuario")
        fragmentTransaction.commit()
    }

    private fun verFragmentoChats(){
        binding.tvTitulo.text = "Chats"
        val fragment = FragmentChats()
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(binding.fragmentoFL.id, fragment, "Fragment Chats")
        fragmentTransaction.commit()
    }
}

