package com.example.taximeterapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.test.databinding.ActivityProfileBinding
import com.example.taximeterapp.viewmodel.TaxiMeterViewModel
import com.example.test.R

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val viewModel: TaxiMeterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.driver_profile)

        setupProfile()
        setupClickListeners()
    }

    private fun setupProfile() {
        viewModel.driverProfile.observe(this) { profile ->
            binding.tvDriverName.text = "${profile.name} ${profile.surname}"
            binding.tvDriverAge.text = "${getString(R.string.age)}: ${profile.age}"
            binding.tvDriverLicense.text = "${getString(R.string.license_type)}: ${profile.licenseType}"
            binding.tvTaxiNumber.text = "Taxi #${profile.taxiNumber}"
            binding.tvPhoneNumber.text = profile.phoneNumber
        }
    }

    private fun setupClickListeners() {
        binding.btnShowQrCode.setOnClickListener {
            val intent = Intent(this, QRCodeActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}