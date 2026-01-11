package com.example.universitycourseapp.view

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.universitycourseapp.R
import com.example.universitycourseapp.model.ConferenceDatabase
import com.example.universitycourseapp.model.Participant
import com.example.universitycourseapp.repository.ParticipantRepository
import com.example.universitycourseapp.viewmodel.ParticipantViewModel
import com.example.universitycourseapp.viewmodel.ParticipantViewModelFactory
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class RegistrationActivity : AppCompatActivity() {

    private lateinit var viewModel: ParticipantViewModel
    private var photoUri: String = ""
    private lateinit var ivProfilePhoto: ImageView

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as? Bitmap
            imageBitmap?.let {
                ivProfilePhoto.setImageBitmap(it)
                photoUri = saveImageToInternalStorage(it)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        val database = ConferenceDatabase.getDatabase(this)
        val repository = ParticipantRepository(database.participantDao())
        val factory = ParticipantViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ParticipantViewModel::class.java]

        ivProfilePhoto = findViewById(R.id.ivProfilePhoto)
        setupSpinner()
        setupListeners()
    }

    private fun setupSpinner() {
        val spinner: Spinner = findViewById(R.id.spinnerTitle)
        val titles = arrayOf("Prof", "Dr", "Student")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, titles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun setupListeners() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Registration"

        findViewById<View>(R.id.btnConferenceInfo).setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://ankarabilim.edu.tr"))
            startActivity(intent)
        }

        ivProfilePhoto.setOnClickListener {
            if (checkCameraPermission()) {
                openCamera()
            } else {
                requestCameraPermission()
            }
        }

        findViewById<View>(R.id.btnRegister).setOnClickListener {
            registerUser()
        }

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    private fun registerUser() {
        val etUserId = findViewById<EditText>(R.id.etUserId)
        val etFullName = findViewById<EditText>(R.id.etFullName)
        val spinnerTitle = findViewById<Spinner>(R.id.spinnerTitle)
        val rgType = findViewById<RadioGroup>(R.id.rgType)
        
        val userIdStr = etUserId.text.toString()
        val fullName = etFullName.text.toString()
        val title = spinnerTitle.selectedItem.toString()
        
        if (userIdStr.isEmpty() || fullName.isEmpty() || rgType.checkedRadioButtonId == -1) {
            Toast.makeText(this, getString(R.string.err_missing_fields), Toast.LENGTH_SHORT).show()
            return
        }

        val userId = userIdStr.toInt()
        val selectedId = rgType.checkedRadioButtonId
        val radioButton = findViewById<RadioButton>(selectedId)
        val type = radioButton.text.toString()

        val participant = Participant(userId, fullName, title, type, photoUri)
        viewModel.registerParticipant(participant)
        
        Toast.makeText(this, getString(R.string.msg_saved), Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 100)
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        try {
            cameraLauncher.launch(intent)
        } catch (e: Exception) {
             Toast.makeText(this, "Camera not found", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera()
            } else {
                Toast.makeText(this, "Camera permission required to take photo", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun saveImageToInternalStorage(bitmap: Bitmap): String {
        val filename = "profile_${UUID.randomUUID()}.jpg"
        val file = File(filesDir, filename)
        try {
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos)
            fos.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return file.absolutePath
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
