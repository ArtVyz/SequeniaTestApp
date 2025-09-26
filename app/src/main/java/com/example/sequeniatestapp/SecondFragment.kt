package com.example.sequeniatestapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.sequeniatestapp.databinding.FragmentSecondBinding

class SecondFragment : Fragment() {
    private var _binding: FragmentSecondBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSecondBinding.inflate(inflater, container, false)
        return binding.root
    }

    val args: SecondFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val films = args.filmNameArg
        binding.arrowBack.setOnClickListener {
            findNavController().navigate(R.id.action_SecondFragment_to_FirstFragment)
        }
        binding.filmNameHeading.text = films.name
        Glide
            .with(this)
            .load(films.image_url)
            .into(this.binding.filmPosterSecond)
        binding.localizedFilmName.text = films.localized_name
        binding.genresAndYear.text = "${films.genres?.joinToString(", ")}, ${films.year} год"
        binding.rating.text = films.rating.toString() + " КиноПоиск"
        binding.description.text = films.description
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}