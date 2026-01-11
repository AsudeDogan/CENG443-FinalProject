package com.example.universitycourseapp.view

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.universitycourseapp.R
import com.example.universitycourseapp.model.ConferenceDatabase
import com.example.universitycourseapp.model.Participant
import com.example.universitycourseapp.repository.ParticipantRepository
import com.example.universitycourseapp.viewmodel.ParticipantViewModel
import com.example.universitycourseapp.viewmodel.ParticipantViewModelFactory

class VerificationActivity : AppCompatActivity() {

    private lateinit var viewModel: ParticipantViewModel
    private lateinit var layoutVerification: LinearLayout
    private lateinit var layoutResult: LinearLayout
    private lateinit var etVerifyId: EditText
    private lateinit var ivVerifyPhoto: ImageView
    private lateinit var tvVerifyName: TextView
    private lateinit var tvVerifyType: TextView
    private lateinit var tvVerifyTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification)

        val database = ConferenceDatabase.getDatabase(this)
        val repository = ParticipantRepository(database.participantDao())
        val factory = ParticipantViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ParticipantViewModel::class.java]

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Verification"

        initViews()
        findViewById<View>(R.id.btnVerify).setOnClickListener {
            verifyUser()
        }

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    private fun initViews() {
        layoutVerification = findViewById(R.id.layoutVerification)
        layoutResult = findViewById(R.id.layoutResult)
        etVerifyId = findViewById(R.id.etVerifyId)
        ivVerifyPhoto = findViewById(R.id.ivVerifyPhoto)
        tvVerifyName = findViewById(R.id.tvVerifyName)
        tvVerifyType = findViewById(R.id.tvVerifyType)
        tvVerifyTitle = findViewById(R.id.tvVerifyTitle)
    }

    private fun verifyUser() {
        val idStr = etVerifyId.text.toString()
        if (idStr.isEmpty()) {
            Toast.makeText(this, "Please enter an ID", Toast.LENGTH_SHORT).show()
            return
        }

        val id = idStr.toInt()
        viewModel.getParticipant(id).observe(this) { participant ->
            updateUI(participant)
        }
    }

    private fun updateUI(participant: Participant?) {
        if (participant != null) {
            layoutResult.visibility = View.VISIBLE
            tvVerifyName.text = getString(R.string.label_name, participant.fullName)
            tvVerifyType.text = getString(R.string.label_type, participant.registrationType)
            tvVerifyTitle.text = "Title: ${participant.title}"

            if (participant.profilePhotoUri.isNotEmpty()) {
                val bitmap = BitmapFactory.decodeFile(participant.profilePhotoUri)
                ivVerifyPhoto.setImageBitmap(bitmap)
            } else {
                ivVerifyPhoto.setImageResource(R.drawable.ic_launcher_foreground)
            }

            val colorRes = when (participant.registrationType) {
                "Full" -> R.color.status_green
                "Student" -> R.color.status_blue
                "None" -> R.color.status_orange
                else -> R.color.white
            }
            layoutVerification.setBackgroundColor(ContextCompat.getColor(this, colorRes))
            
            Toast.makeText(this, getString(R.string.msg_user_verified), Toast.LENGTH_SHORT).show()

        } else {
            layoutResult.visibility = View.GONE
            layoutVerification.setBackgroundColor(ContextCompat.getColor(this, R.color.status_red))
            Toast.makeText(this, getString(R.string.msg_user_not_found), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
