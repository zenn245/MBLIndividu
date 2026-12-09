package com.example.zain_uchrowi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val qrTriggers = mapOf<Int, String?>(
            R.id.btnQrGenerator to null,
            R.id.cardPromo to "SIMAJU-PROMO-WELLNESS25",
            R.id.cardProduct1 to "SIMAJU-PROD-BONEJOINT-B12",
            R.id.cardProduct2 to "SIMAJU-PROD-TURMERIC-DAILY"
        )
        qrTriggers.forEach { (viewId, initialQrText) ->
            view.findViewById<View>(viewId)?.setOnClickListener {
                openQrGenerator(initialQrText)
            }
        }
    }

    private fun openQrGenerator(initialQrText: String?) {
        val intent = Intent(requireContext(), QrCodeActivity::class.java).apply {
            if (!initialQrText.isNullOrBlank()) {
                putExtra(QrCodeActivity.EXTRA_QR_TEXT, initialQrText)
            }
        }
        startActivity(intent)
    }
}
