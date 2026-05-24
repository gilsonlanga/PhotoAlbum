package com.langa.photoalbum.adapter

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.langa.photoalbum.databinding.ImageItemBinding
import com.langa.photoalbum.model.MyImages
import com.langa.photoalbum.util.ConvertImage
import com.langa.photoalbum.view.UpdateImageActivity

class MyImagesAdapter(val activity: Activity) : RecyclerView.Adapter<MyImagesAdapter.MyImagesViewHolder>() {

    var imageList : List<MyImages> = ArrayList()

    fun setImage(images : List<MyImages>) {

        this.imageList = images
        notifyDataSetChanged()

    }

    class MyImagesViewHolder(val itemBiding : ImageItemBinding) : RecyclerView.ViewHolder(itemBiding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyImagesViewHolder {

        val view = ImageItemBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return MyImagesViewHolder(view)

    }

    override fun onBindViewHolder(
        holder: MyImagesViewHolder,
        position: Int
    ) {

        val myImage = imageList[position]
        with(holder){

            itemBiding.textViewTitle.text = myImage.imageTitle
            itemBiding.textViewDescription.text = myImage.imageDescription
            val imageAsBitmap = ConvertImage.convertToBitmap(myImage.imageAsString)
            itemBiding.imageView.setImageBitmap(imageAsBitmap)

            itemBiding.cardView.setOnClickListener {

                val intent = Intent(activity, UpdateImageActivity::class.java)
                intent.putExtra("id",myImage.imageId)
                activity.startActivity(intent)

            }

        }

    }

    override fun getItemCount(): Int {
        return imageList.size
    }

    fun returnItemAtGivenPosition(position: Int) : MyImages {

        return imageList[position]

    }



}