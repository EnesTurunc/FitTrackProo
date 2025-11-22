package com.example.fittrackpro

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fittrackpro.R.id.main
import com.google.firebase.auth.FirebaseAuth
import android.content.Intent
import androidx.navigation.Navigation
import com.example.fittrackpro.R.id.mobile_navigation
import com.example.fittrackpro.R.id.navigation_dashboard
import com.example.fittrackpro.databinding.FragmentDashboardBinding
import com.example.fittrackpro.ui.home.HomeFragment


class MainActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        auth = FirebaseAuth.getInstance()

        // Sistem çubukları için padding ayarlama
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Diğer başlangıç kodlarınızı buraya ekleyin


    val kullaniciadi = findViewById<EditText>(R.id.username)
        val parola = findViewById<EditText>(R.id.password)
        val girisyap = findViewById<Button>(R.id.button)
        val kytolbuttonu = findViewById<Button>(R.id.button2)

        girisyap.setOnClickListener{
            val email = kullaniciadi.text.toString()
            val password = parola.text.toString()

            if(email.isNotEmpty() && password.isNotEmpty()){
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if(task.isSuccessful) {
                            Toast.makeText(this, "Giriş başarılı", Toast.LENGTH_LONG).show()
                            val intent = Intent(this, Dashboard::class.java)
                            startActivity(intent)

                        }else{
                            Toast.makeText(this, "Giriş Başarısız", Toast.LENGTH_LONG).show()

                        }                        }
            }
            else{
                Toast.makeText(this, "Lütfen e-posta ve parola giriniz", Toast.LENGTH_LONG).show()
            }

            
        }
        kytolbuttonu.setOnClickListener{
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }



    }
}
