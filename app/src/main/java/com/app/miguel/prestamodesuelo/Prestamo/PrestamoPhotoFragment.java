package com.app.miguel.prestamodesuelo.Prestamo;


import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.content.ContextCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.BaseActivity;
import com.app.miguel.prestamodesuelo.R;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.io.File;
import java.io.IOException;
import java.security.acl.Permission;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * A simple {@link Fragment} subclass.
 */
public class PrestamoPhotoFragment extends Fragment implements Permission {

    private int REQUEST_IMAGE_CAPTURE = 1;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1414;
    private static final int PICTURE_PERMISSION_REQUEST_CODE = 1313;
    private static final int READ_PERMISSION_REQUEST_CODE = 222;
    private static final int WRITE_PERMISSION_REQUEST_CODE = 777;
    private int SELECT_PICTURE = 2;
    private String mCurrentPhotoPath;
    private Button buttonNext;
    private Button buttonPicture;
    private TextView buttonBack;
    private BaseActivity homeActivity;
    private boolean imageTaken;
    private ImageView imageView;
    private File photoFile;


    public PrestamoPhotoFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            this.imageTaken = (boolean) savedInstanceState.get("imageTaken");
            this.mCurrentPhotoPath = savedInstanceState.getString("mCurrentPhotoPath");
            this.photoFile = (File) savedInstanceState.get("photoFile");
            setPhoto();
        }
        return inflater.inflate(R.layout.fragment_prestamo_photo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (savedInstanceState != null) {
            this.imageTaken = (boolean) savedInstanceState.get("imageTaken");
            this.mCurrentPhotoPath = savedInstanceState.getString("mCurrentPhotoPath");
            this.photoFile = (File) savedInstanceState.get("photoFile");
            setPhoto();
        }

        homeActivity = (BaseActivity) getContext();
        initViews();

    }

    @Override
    public void onResume() {
        super.onResume();
        setPhoto();
//        if (imageTaken != null || mCurrentPhotoPath != null || photoFile != null) {
//            buttonNext.setVisibility(View.VISIBLE);
//        } else {
//            buttonNext.setVisibility(View.GONE);
//        }
    }

    @SuppressLint("NewApi")
    private boolean permissions() {
        if (getContext().checkSelfPermission(android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            String[] permissions = (new String[]{Manifest.permission.CAMERA});
            requestPermissions(permissions, 0);
        }

        return true;
    }

    private void initViews() {
        imageView = getView().findViewById(R.id.cameraImage);
        buttonPicture = getView().findViewById(R.id.btn_picture);
        buttonNext = getView().findViewById(R.id.btn_next);
        buttonBack = getView().findViewById(R.id.back_button);

        buttonPicture.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                takePicture();
            }
        });

        buttonNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Fragment fragment = new PrestamoSummaryFragment();
                String tag = fragment.getClass().getSimpleName();
                FragmentManager manager = homeActivity.getSupportFragmentManager();
                FragmentTransaction ft = manager.beginTransaction();
                ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                ft.replace(R.id.container, fragment, tag);
                ft.addToBackStack(null);
                ft.commit();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.getSupportFragmentManager().popBackStackImmediate();
            }
        });
    }

    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
//        File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        File storageDir = getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName, // prefix
                ".jpg", // suffix
                storageDir      // directory
        );

        // Save a file: path for use with ACTION_VIEW intents
        mCurrentPhotoPath = image.getAbsolutePath();
        return image;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        for (int index = 0; index < permissions.length; index++) {
            String value = permissions[index];
            if ((value.equals(Manifest.permission.CAMERA) && grantResults[index] == PackageManager.PERMISSION_GRANTED) ||
                    (value.equals(Manifest.permission.READ_EXTERNAL_STORAGE) && grantResults[index] == PackageManager.PERMISSION_GRANTED) ||
                    (value.equals(Manifest.permission.WRITE_EXTERNAL_STORAGE) && grantResults[index] == PackageManager.PERMISSION_GRANTED)) {
                takePicture();
            }
            if (value.equals(Manifest.permission.ACCESS_FINE_LOCATION) && grantResults[index] == PackageManager.PERMISSION_GRANTED) {
//                homeActivity.saveLocation();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK) {
            imageTaken = true;
            System.out.println("SACAR FOTO");
            ImageView imageView = (ImageView) getView().findViewById(R.id.cameraImage);
//            imageTaken = (Bitmap) data.getExtras().get("data");
            setPhoto();

//            homeActivity.setUriImagenEquipo(data.getExtras().get("data").toString());
        } else {
            imageTaken = false;
        }
    }

    private void takePicture() {
        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
        int permissionCheckCamera = ContextCompat.checkSelfPermission(homeActivity, Manifest.permission.CAMERA);
        int permissionCheckRead = ContextCompat.checkSelfPermission(homeActivity, Manifest.permission.READ_EXTERNAL_STORAGE);
        int permissionCheckWrite = ContextCompat.checkSelfPermission(homeActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if ((permissionCheckCamera == PackageManager.PERMISSION_GRANTED) &&
                (permissionCheckRead == PackageManager.PERMISSION_GRANTED) &&
                (permissionCheckWrite == PackageManager.PERMISSION_GRANTED)) {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (photoFile != null) {
                mCurrentPhotoPath = photoFile.getAbsolutePath();
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(photoFile));
                startActivityForResult(cameraIntent, REQUEST_IMAGE_CAPTURE);
            }
//            homeActivity.saveLocation();
        } else {
            if (permissionCheckCamera != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, PICTURE_PERMISSION_REQUEST_CODE);
            }
            if (permissionCheckWrite != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, WRITE_PERMISSION_REQUEST_CODE);
            }
            if (permissionCheckRead != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, READ_PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void saveLocation() {
        int permissionCheck = ContextCompat.checkSelfPermission(homeActivity, Manifest.permission.ACCESS_FINE_LOCATION);
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
//            homeActivity.saveLocation();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void setPhoto() {
        Picasso.with(getContext()).load(photoFile).placeholder(R.drawable.ic_image).noFade().into(imageView);
        SessionManager.getsInstance().setPhotoPath(mCurrentPhotoPath);
        homeActivity.setPhotoFile(photoFile);
        homeActivity.setUriImagenEquipo(mCurrentPhotoPath);
        if (photoFile != null && imageTaken) {
            buttonNext.setVisibility(View.VISIBLE);
            try {
                homeActivity.imageToBase64(photoFile);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            buttonNext.setVisibility(View.GONE);
        }
    }

    private Target target = new Target() {
        @Override
        public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {

            imageView.setImageBitmap(bitmap);
        }

        @Override
        public void onBitmapFailed(Drawable errorDrawable) {
            imageView.setImageDrawable(errorDrawable);
        }

        @Override
        public void onPrepareLoad(Drawable placeHolderDrawable) {
            imageView.setImageDrawable(placeHolderDrawable);
        }
    };
}
