package com.gabe850.animes.ui

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.gabe850.animes.R

/** Tela provisória para as abas que ainda não existem. */
class PlaceholderFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        TextView(requireContext()).apply {
            text = requireArguments().getString(ARG_TEXT)
            gravity = Gravity.CENTER
            textSize = 16f
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
        }

    companion object {
        private const val ARG_TEXT = "text"

        fun newInstance(text: String) = PlaceholderFragment().apply {
            arguments = bundleOf(ARG_TEXT to text)
        }
    }
}
