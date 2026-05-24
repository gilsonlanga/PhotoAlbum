package com.langa.photoalbum.view

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.langa.photoalbum.R
import com.langa.photoalbum.databinding.ActivityUpdateImageBinding
import com.langa.photoalbum.model.MyImages
import com.langa.photoalbum.util.ConvertImage
import com.langa.photoalbum.viewmodel.MyImagesViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UpdateImageActivity : AppCompatActivity() {

    lateinit var updateImageBiding : ActivityUpdateImageBinding
    var id = -1
    lateinit var viewModel: MyImagesViewModel
    var imageAsString = ""
    lateinit var activityResultLauncherForSelectImage : ActivityResultLauncher<Intent>
    lateinit var selectedImage : Bitmap
    var control = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        updateImageBiding = ActivityUpdateImageBinding.inflate(layoutInflater)
        setContentView(updateImageBiding.root)

        viewModel = ViewModelProvider(this)[MyImagesViewModel::class.java]
        getAndSetData()

        //register
        registerActivityForSelectImage()


        updateImageBiding.imageViewUpdateImage.setOnClickListener {

            //access the image
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            // startActivityForResult -> Before API 30
            activityResultLauncherForSelectImage.launch(intent)

        }

        updateImageBiding.buttonUpdate.setOnClickListener {

            updateImageBiding.buttonUpdate.text = "Updating... Please Wait"
            updateImageBiding.buttonUpdate.isEnabled = false

            GlobalScope.launch(Dispatchers.IO) {

                val updatedTitle = updateImageBiding.editTextUpdateTitle.text.toString()
                val updatedDescription = updateImageBiding.editTextUpdateDescription.text.toString()

                if(control) {

                    val newImageAsString = ConvertImage.convertToString(selectedImage)
                    if(newImageAsString != null) {

                        imageAsString = newImageAsString

                    } else {

                        Toast.makeText(applicationContext,"There is a problem, please select a new image",Toast.LENGTH_SHORT).show()

                    }

                }

                val myUpdatedImage = MyImages(updatedTitle,updatedDescription,imageAsString)
                myUpdatedImage.imageId = id
                viewModel.update(myUpdatedImage)
                finish()

            }



        }

        updateImageBiding.toolbarUpdateImage.setNavigationOnClickListener {

            finish()

        }

    }

    fun getAndSetData() {

        id = intent.getIntExtra("id",-1)
        if(id != -1) {

            CoroutineScope(Dispatchers.IO).launch {

                val myImage = viewModel.getItemById(id)

                withContext(Dispatchers.Main){

                    updateImageBiding.editTextUpdateTitle.setText(myImage.imageTitle)
                    updateImageBiding.editTextUpdateDescription.setText(myImage.imageDescription)
                    imageAsString = myImage.imageAsString
                    val imageAsBitmap = ConvertImage.convertToBitmap(imageAsString)
                    updateImageBiding.imageViewUpdateImage.setImageBitmap(imageAsBitmap)

                }

            }



        }

    }

    fun registerActivityForSelectImage() {

        activityResultLauncherForSelectImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            // result of the intent
            val resultCode = result.resultCode
            val imageData = result.data

            if(resultCode == RESULT_OK && imageData != null) {

                val imageUri = imageData.data

                imageUri?.let {

                    if (Build.VERSION.SDK_INT >= 28) {

                        val imageSource = ImageDecoder.createSource(this.contentResolver,it)
                        selectedImage = ImageDecoder.decodeBitmap(imageSource)
                    } else {

                        selectedImage = MediaStore.Images.Media.getBitmap(this.contentResolver,imageUri)

                    }

                    updateImageBiding.imageViewUpdateImage.setImageBitmap(selectedImage)
                    control = true

                }



            }


        }

    }

}