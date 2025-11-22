package com.example.fittrackpro.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.fittrackpro.R

class DashboardFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // fragment_dashboard.xml dosyasını inflate ediyoruz
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }
}
