package com.example.fittrackpro

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Intent

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build

// İnternet bağlantısını kontrol eden fonksiyon
fun isNetworkAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            else -> false
        }
    } else {
        val networkInfo = connectivityManager.activeNetworkInfo ?: return false
        return networkInfo.isConnected
    }
}




class RegisterActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth // Firebase Auth
    private lateinit var firestore: FirebaseFirestore // Firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registeractivity) // Kayıt ekranının layout dosyasını belirle

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val kullaniciadi = findViewById<EditText>(R.id.kytkullanici) // Kullanıcı adı için ayrı bir EditText kullanın
        val email = findViewById<EditText>(R.id.kytmail) // Email alanı
        val passworddd = findViewById<EditText>(R.id.kytpassword) // Parola
        val passwordd = findViewById<EditText>(R.id.kytpassword2) // Parola tekrar
        val kytbtn = findViewById<Button>(R.id.btnkayitol) // Kayıt ol butonu
        val girisyapbtn = findViewById<Button>(R.id.button3) // Giriş yap butonu

        kytbtn.setOnClickListener {
            val email2 = email.text.toString()
            val kullaniciadi2 = kullaniciadi.text.toString()
            val password = passworddd.text.toString()
            val password2 = passwordd.text.toString()

            if (email2.isNotEmpty() && kullaniciadi2.isNotEmpty() && password.isNotEmpty() && password2.isNotEmpty()) {
                if (password == password2) {
                    // Şifre uzunluğu kontrolü
                    if (password.length < 6) {
                        Toast.makeText(this, "Parola en az 6 karakter olmalı", Toast.LENGTH_LONG).show()
                    } else {
                        // Firebase ile kullanıcı oluşturma
                        auth.createUserWithEmailAndPassword(email2, password)
                            .addOnCompleteListener(this) { task ->
                                if (task.isSuccessful) {
                                    Toast.makeText(this, "Başarıyla kayıt oluşturuldu", Toast.LENGTH_LONG).show()
                                    // Kullanıcı başarıyla kaydedildi, Firestore'a ek bilgi kaydet
                                    val uid = auth.currentUser?.uid
                                    val userData = hashMapOf(
                                        "kullaniciadi" to kullaniciadi2,
                                        "email" to email2
                                    )

                                    // Kullanıcı verilerini Firestore'a kaydet
                                    uid?.let { userId ->
                                        firestore.collection("users").document(userId).set(userData)
                                            .addOnSuccessListener {
                                                Toast.makeText(this, "Kullanıcı bilgileri başarıyla kaydedildi", Toast.LENGTH_LONG).show()
                                            }
                                            .addOnFailureListener { e ->
                                                Toast.makeText(this, "Bilgiler kaydedilemedi: ${e.message}", Toast.LENGTH_LONG).show()
                                                e.printStackTrace()
                                            }
                                    }
                                } else {
                                    // Kayıt başarısız olduğunda hata mesajı gösterme
                                    task.exception?.let {
                                        Toast.makeText(this, "Kayıt başarısız: ${it.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                    }
                } else {
                    Toast.makeText(this, "Parolalar eşleşmiyor", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "Lütfen tüm alanları doldurun", Toast.LENGTH_LONG).show()
            }
        }

        // Giriş yap butonuna tıklandığında MainActivity'ye geçiş yap
        girisyapbtn.setOnClickListener{
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }
}
