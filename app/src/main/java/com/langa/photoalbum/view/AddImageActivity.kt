package com.langa.photoalbum.view

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.registerForActivityResult
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.langa.photoalbum.R
import com.langa.photoalbum.databinding.ActivityAddImageBinding
import com.langa.photoalbum.model.MyImages
import com.langa.photoalbum.util.ControlPermission
import com.langa.photoalbum.util.ConvertImage
import com.langa.photoalbum.viewmodel.MyImagesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class AddImageActivity : AppCompatActivity() {

    lateinit var addImageBiding : ActivityAddImageBinding
    lateinit var activityResultLauncherForSelectImage : ActivityResultLauncher<Intent>
    lateinit var selectedImage : Bitmap
    lateinit var myImagesViewModel : MyImagesViewModel
    var control = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addImageBiding = ActivityAddImageBinding.inflate(layoutInflater)
        setContentView(addImageBiding.root)

        myImagesViewModel = ViewModelProvider(this)[MyImagesViewModel::class.java]

        //register
        registerActivityForSelectImage()

        addImageBiding.imageViewAddImage.setOnClickListener {

            if(ControlPermission.checkPermission(this)) {

                //access the image
                val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                // startActivityForResult -> Before API 30
                activityResultLauncherForSelectImage.launch(intent)

            } else {

                if(Build.VERSION.SDK_INT >= 33) {
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
                        1
                    )
                } else {

                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                        1
                    )

                }

            }

        }

        addImageBiding.buttonAdd.setOnClickListener {

            if(control) {

                addImageBiding.buttonAdd.text = "Uploading... Please Wait"
                addImageBiding.buttonAdd.isEnabled = false

                GlobalScope.launch(Dispatchers.IO) {

                    val title = addImageBiding.editTextAddTitle.text.toString()
                    val description = addImageBiding.editTextAddDescription.text.toString()
                    val imageAsString = ConvertImage.convertToString(selectedImage)
                    if(imageAsString != null) {

                        myImagesViewModel.insert(MyImages(title,description,imageAsString))
                        control = false
                        finish()

                    } else {
                        Toast.makeText(applicationContext,"There is a problem, please select a new image",Toast.LENGTH_SHORT).show()
                    }

                }



            } else {
                Toast.makeText(applicationContext,"Please select a image",Toast.LENGTH_SHORT).show()
            }





        }


        addImageBiding.toolbarAddImage.setNavigationOnClickListener {

            finish()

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

                    addImageBiding.imageViewAddImage.setImageBitmap(selectedImage)
                    control = true

                }



            }


        }

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String?>,
        grantResults: IntArray,
        deviceId: Int
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId)

        if(requestCode == 1 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            //access the image
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            // startActivityForResult -> Before API 30
            activityResultLauncherForSelectImage.launch(intent)

        }

    }

}