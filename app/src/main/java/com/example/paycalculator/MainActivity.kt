package com.example.paycalculator

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged

class MainActivity : AppCompatActivity() {

    private lateinit var etHours: EditText
    private lateinit var etRate: EditText
    private lateinit var etTaxRate: EditText

    private lateinit var tvPay: TextView
    private lateinit var tvOvertime: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvTax: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etHours = findViewById(R.id.etHours)
        etRate = findViewById(R.id.etRate)
        etTaxRate = findViewById(R.id.etTaxRate)

        tvPay = findViewById(R.id.tvPay)
        tvOvertime = findViewById(R.id.tvOvertime)
        tvTotal = findViewById(R.id.tvTotal)
        tvTax = findViewById(R.id.tvTax)

        findViewById<Button>(R.id.btnCalculate).setOnClickListener { calculate() }
        findViewById<Button>(R.id.btnAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }

        listOf(etHours, etRate, etTaxRate).forEach { it.doAfterTextChanged { clearOutputs() } }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_about -> {
                startActivity(Intent(this, AboutActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun calculate() {
        val hours = etHours.text.toString().toDoubleOrNull()
        val rate = etRate.text.toString().toDoubleOrNull()
        var taxRate = etTaxRate.text.toString().toDoubleOrNull()

        if (hours == null || rate == null || taxRate == null) {
            Toast.makeText(this, getString(R.string.err_enter_all), Toast.LENGTH_SHORT).show()
            return
        }
        if (hours < 0 || rate < 0 || taxRate < 0) {
            Toast.makeText(this, getString(R.string.err_negative), Toast.LENGTH_SHORT).show()
            return
        }

        // accept 0.13 or 13
        if (taxRate > 1) taxRate /= 100.0

        val (pay, overtimePay, totalPay) = computePay(hours, rate)
        val tax = pay * taxRate // tax is on base pay only

        tvPay.text = getString(R.string.money_format, pay)
        tvOvertime.text = getString(R.string.money_format, overtimePay)
        tvTotal.text = getString(R.string.money_format, totalPay)
        tvTax.text = getString(R.string.money_format, tax)
    }

    private fun clearOutputs() {
        tvPay.text = "--"
        tvOvertime.text = "--"
        tvTotal.text = "--"
        tvTax.text = "--"
    }

    private fun computePay(hours: Double, rate: Double): Triple<Double, Double, Double> {
        return if (hours <= 40.0) {
            val pay = hours * rate
            Triple(pay, 0.0, pay)
        } else {
            val base = 40.0 * rate
            val overtime = (hours - 40.0) * rate * 1.5
            Triple(base, overtime, base + overtime)
        }
    }
}
