package com.example.sequeniatestapp

import android.os.Bundle
import android.util.TypedValue
import android.view.*
import android.widget.CheckBox
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.example.sequeniatestapp.databinding.FragmentFirstBinding
import com.example.sequeniatestapp.entity.Films
import com.example.sequeniatestapp.ui.AdapterFilms
import com.google.android.material.snackbar.Snackbar

class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by viewModels()
    private val adapterFilms = AdapterFilms(::onItemClick)
    private var selectedGenre: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.filmsListRecycler.adapter = adapterFilms

        // Показываем прогрессбар перед началом загрузки
        showLoading(true)

        // Наблюдатель за списком фильмов
        viewModel.currentRequest.observe(viewLifecycleOwner, Observer { films ->
            if (films.isNotEmpty()) {
                adapterFilms.checkFilm(films.sortedBy { it.localized_name }, selectedGenre)
                updateGenresFilter(films)
                showLoading(false)
            } else {
                // ничего не делаем, если пришел пустой список
            }
        })

        // Наблюдатель за ошибками
        viewModel.errorMessage.observe(viewLifecycleOwner, Observer { errorMsg ->
            if (!errorMsg.isNullOrBlank()) {
                showNetworkErrorSnackbar(errorMsg)
                viewModel.errorMessage.value = ""
            }
        })

        viewModel.getFilmsModel()
    }

    //  Фильтр жанров
    private fun updateGenresFilter(films: List<Films>) {
        binding.genreLayout.removeAllViews()
        films.flatMap { it.genres!! }.distinct().sorted().forEach { genreName ->
            createGenreCheckBox(genreName)
        }
    }

    //  Чекбоксы
    private fun createGenreCheckBox(genreName: String) {
        val checkBox = CheckBox(context)
        checkBox.id = View.generateViewId()
        checkBox.text = genreName
        checkBox.buttonDrawable = null
        checkBox.background =
            ContextCompat.getDrawable(requireContext(), R.drawable.background_selector)
        checkBox.setOnCheckedChangeListener { _, isChecked ->
            handleGenreSelection(isChecked, genreName)
        }
        binding.genreLayout.addView(checkBox)
    }

    //   Вункция сортировки жанров
    private fun handleGenreSelection(isChecked: Boolean, genreName: String) {
        if (isChecked) {
            // Если выбрали другой жанр, снимаем предыдущий
            if (selectedGenre != null) {
                unselectPreviousCheckbox(selectedGenre!!)
            }
            selectedGenre = genreName
        } else {
            // Отмена выбора текущего жанра
            if (selectedGenre == genreName) {
                selectedGenre = null
            }
        }
        // Применяем фильтр
        adapterFilms.checkFilm(
            viewModel.currentRequest.value!!.sortedBy { it.localized_name },
            selectedGenre
        )
    }

    // Снятие отметки с жанра
    private fun unselectPreviousCheckbox(previousSelectedGenre: String) {
        for (i in 0 until binding.genreLayout.childCount) {
            val child = binding.genreLayout.getChildAt(i)
            if (child is CheckBox && child.text == previousSelectedGenre) {
                child.isChecked = false
            }
        }
    }

    // Функция перехода по клику на фильм
    fun onItemClick(item: Films?) {
        val action = FirstFragmentDirections.actionFirstFragmentToSecondFragment(item!!)
        findNavController().navigate(action)
    }

    // Всплывающее уведомление об ошибке сети с кнопкой "Повторить"
    private fun showNetworkErrorSnackbar(errorMessage: String) {
        val blackColor = ContextCompat.getColor(requireContext(), android.R.color.black)
        val yellowColor = ContextCompat.getColor(requireContext(), R.color.yellow)

        Snackbar.make(binding.root, errorMessage, Snackbar.LENGTH_INDEFINITE)
            .setAction("Повторить") { retryLoading() }
            .also { snackBar ->
                snackBar.view.setBackgroundColor(blackColor)
                snackBar.setActionTextColor(yellowColor)
                snackBar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_action)?.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            }
            .show()
    }

    // Повторная попытка загрузки данных
    private fun retryLoading() {
        viewModel.getFilmsModel()
        showLoading(true)
    }

    // Показ спрятаных вьюшек
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.headingGenre.visibility = if (show) View.GONE else View.VISIBLE
        binding.filmsTvHeading.visibility = if (show) View.GONE else View.VISIBLE
        binding.headingFilmsInformation.visibility = if (show) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}