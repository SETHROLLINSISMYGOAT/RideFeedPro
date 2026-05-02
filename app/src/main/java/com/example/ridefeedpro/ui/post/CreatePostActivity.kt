package com.example.ridefeedpro.ui.post

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.ridefeedpro.R
import com.example.ridefeedpro.data.local.AppDatabase
import com.example.ridefeedpro.data.remote.PostFirestoreSource
import com.example.ridefeedpro.data.remote.StorageSource
import com.example.ridefeedpro.data.repository.PostRepository
import com.google.firebase.auth.FirebaseAuth

class CreatePostActivity : AppCompatActivity() {

    private lateinit var imageUri: Uri

    private lateinit var repository: PostRepository

    private val launcher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            imageUri = uri
            findViewById<ImageView>(R.id.previewImage).setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_post)

        repository = PostRepository(
            PostFirestoreSource(),
            StorageSource(),
            AppDatabase.getDatabase(this).postDao()
        )

        val pickImageBtn = findViewById<Button>(R.id.pickImageBtn)
        val uploadBtn = findViewById<Button>(R.id.uploadBtn)
        val caption = findViewById<EditText>(R.id.caption)

        pickImageBtn.setOnClickListener {
            launcher.launch("image/*")
        }

        uploadBtn.setOnClickListener {

            val user = FirebaseAuth.getInstance().currentUser
                ?: return@setOnClickListener

            if (!::imageUri.isInitialized) {
                Toast.makeText(this, "Select image first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            repository.createPostWithImage(
                imageUri,
                caption.text.toString(),
                user.uid
            ) { success, error ->

                if (success) {
                    Log.d("POST1", "Post created successfully")
                    Toast.makeText(this, "Post uploaded", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}