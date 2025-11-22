package com.example.fittrackpro

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Dashboard : ComponentActivity(), SensorEventListener {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var sensorManager: SensorManager
    private var stepCounterSensor: Sensor? = null
    private var totalSteps = 0f
    private var previousTotalSteps = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val currentUser = auth.currentUser
        val userId = currentUser?.uid

        val litregiris = findViewById<EditText>(R.id.litregiris)
        val kalorigiris = findViewById<EditText>(R.id.kalorigiris)
        val calismakgiris = findViewById<EditText>(R.id.calismakgiris)
        val litrecikis = findViewById<TextView>(R.id.litrecikis)
        val kaloricikis = findViewById<TextView>(R.id.kaloricikis)
        val calismakcikis = findViewById<TextView>(R.id.calismakcikis)
        val kaydetbtn = findViewById<Button>(R.id.button4)
        val motivasyon = findViewById<TextView>(R.id.motivasyon)
        val gunlukadimsayisi = findViewById<TextView>(R.id.gunlukadimsayisi)

        userId?.let { uid ->
            val userDocRef = firestore.collection("users").document(uid)

            kaydetbtn.setOnClickListener {
                val litreGirilen = litregiris.text.toString().toDoubleOrNull() ?: 0.0
                val kaloriGirilen = kalorigiris.text.toString().toDoubleOrNull() ?: 0.0
                val calismaGirilen = calismakgiris.text.toString().toDoubleOrNull() ?: 0.0

                // Kullanıcının önceki verilerini Firestore'dan çek
                userDocRef.get().addOnSuccessListener { document ->
                    if (document.exists()) {
                        val mevcutLitre = document.getDouble("litre") ?: 0.0
                        val mevcutKalori = document.getDouble("kalori") ?: 0.0
                        val mevcutCalisma = document.getDouble("calisma") ?: 0.0

                        val toplamLitre = mevcutLitre + litreGirilen
                        val toplamKalori = mevcutKalori + kaloriGirilen
                        val toplamCalisma = mevcutCalisma + calismaGirilen

                        val updatedData = hashMapOf(
                            "litre" to toplamLitre,
                            "kalori" to toplamKalori,
                            "calisma" to toplamCalisma
                        )

                        userDocRef.set(updatedData)
                            .addOnSuccessListener {
                                litrecikis.text = toplamLitre.toString()
                                kaloricikis.text = toplamKalori.toString()
                                calismakcikis.text = toplamCalisma.toString()

                                litregiris.text.clear()
                                kalorigiris.text.clear()
                                calismakgiris.text.clear()
                            }
                            .addOnFailureListener { e ->
                                e.printStackTrace()
                            }
                    } else {
                        val newData = hashMapOf(
                            "litre" to litreGirilen,
                            "kalori" to kaloriGirilen,
                            "calisma" to calismaGirilen
                        )

                        userDocRef.set(newData)
                            .addOnSuccessListener {
                                litrecikis.text = litreGirilen.toString()
                                kaloricikis.text = kaloriGirilen.toString()
                                calismakcikis.text = calismaGirilen.toString()

                                litregiris.text.clear()
                                kalorigiris.text.clear()
                                calismakgiris.text.clear()
                            }
                            .addOnFailureListener { e ->
                                e.printStackTrace()
                            }
                    }
                }.addOnFailureListener { e ->
                    e.printStackTrace()
                }
            }

            // Rastgele motivasyon mesajlarını ekle
            val motivasyonmessage = listOf(
                "Rüyalarınızı gerçekleştirmenin en iyi yolu uyanmaktır.",
                "Hayallerimizi söylemek istemeyiz, onları göstermek isteriz.",
                "Atmadığın şutların %100'ünü kaçırırsın.",
                "Hiçbir şeye bir limit koyamazsın. Ne kadar uzağı hayal edersen o kadar yol alırsın.",
                "Daha iyi olmak için başarısızlığı kabullenmek zorundasın.",
                "Hayal edebilirseniz gerçekleştirebilirsiniz.",
                "Bir kere başarısızlığın nasıl bir his olduğu öğrendikten sonra azim başarıyı kovalar.",
                "Tecrübe, ne yapmanız gerektiğini söyler; güven ise yapmanızı sağlar.",
                "İmkansız ve mümkün olan arasındaki fark kararlılıkta yatıyor."
            )

            val randomMessage = motivasyonmessage.random()
            motivasyon.text = randomMessage
        }


        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        // Sensörü başlat
        if (stepCounterSensor != null) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event != null) {
            // Adım sayısını al ve göster
            totalSteps = event.values[0]
            val currentSteps = totalSteps.toInt() - previousTotalSteps.toInt()
            findViewById<TextView>(R.id.gunlukadimsayisi).text = currentSteps.toString()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

    override fun onResume() {
        super.onResume()
        sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }
}
