package com.example.dynamicform

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    private lateinit var formContainer: LinearLayout
    private val formViews = mutableListOf<Pair<String, Any>>()  // Store label + view

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        formContainer = findViewById(R.id.formContainer)

        loadFormFromJSON()
    }

    private fun loadFormFromJSON() {

        val jsonString = assets.open("form.json")
            .bufferedReader()
            .use { it.readText() }

        val jsonArray = JSONArray(jsonString)

        for (i in 0 until jsonArray.length()) {

            val obj = jsonArray.getJSONObject(i)
            val type = obj.getString("type")
            val label = obj.getString("label")
            val required = obj.optBoolean("required", false)

            when (type) {

                "text" -> {
                    val textView = TextView(this)
                    textView.text = label

                    val editText = EditText(this)
                    editText.hint = obj.getString("hint")

                    formContainer.addView(textView)
                    formContainer.addView(editText)

                    formViews.add(Pair(label, editText))
                }

                "dropdown" -> {
                    val textView = TextView(this)
                    textView.text = label

                    val spinner = Spinner(this)

                    val optionsArray = obj.getJSONArray("options")
                    val options = mutableListOf<String>()

                    for (j in 0 until optionsArray.length()) {
                        options.add(optionsArray.getString(j))
                    }

                    val adapter = ArrayAdapter(
                        this,
                        android.R.layout.simple_spinner_item,
                        options
                    )

                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinner.adapter = adapter

                    formContainer.addView(textView)
                    formContainer.addView(spinner)

                    formViews.add(Pair(label, spinner))
                }

                "checkbox" -> {
                    val checkBox = CheckBox(this)
                    checkBox.text = label

                    formContainer.addView(checkBox)

                    formViews.add(Pair(label, checkBox))
                }

                "button" -> {
                    val button = Button(this)
                    button.text = label

                    button.setOnClickListener {
                        validateAndSubmit()
                    }

                    formContainer.addView(button)
                }
            }
        }
    }

    private fun validateAndSubmit() {

        val result = StringBuilder()
        var isValid = true

        for ((label, view) in formViews) {

            when (view) {

                is EditText -> {
                    val value = view.text.toString().trim()
                    if (value.isEmpty()) {
                        view.error = "$label is required"
                        isValid = false
                    }
                    result.append("$label: $value\n")
                }

                is Spinner -> {
                    val value = view.selectedItem.toString()
                    result.append("$label: $value\n")
                }

                is CheckBox -> {
                    val value = view.isChecked
                    if (!value) {
                        Toast.makeText(this, "$label must be checked", Toast.LENGTH_SHORT).show()
                        isValid = false
                    }
                    result.append("$label: $value\n")
                }
            }
        }

        if (isValid) {
            Toast.makeText(this, result.toString(), Toast.LENGTH_LONG).show()
        }
    }
}