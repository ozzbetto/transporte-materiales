package com.app.miguel.prestamodesuelo;


import android.graphics.Bitmap;
import android.media.MediaScannerConnection;
import android.os.Bundle;
import android.os.Environment;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import com.app.miguel.prestamodesuelo.Prestamo.PrestamoSummaryFragment;
import com.app.miguel.prestamodesuelo.Recepcion.RecepcionSummaryFragment;
import com.app.miguel.prestamodesuelo.UserSettings.SessionManager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;


/**
 * A simple {@link Fragment} subclass.
 */
public class PreviewPhotoFragment extends Fragment {

    private static final String IMAGE_DIRECTORY = "/AcarreoArena";
    private ImageView imageView;
    private BaseActivity homeActivity;
    private Button buttonNext;
    private ImageButton buttonRotate;
    private TextView buttonBack;
    private TextView tvUser;
    private TextView tvDate;
    private TextView tvZona;


    public PreviewPhotoFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_preview_photo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        homeActivity = (BaseActivity) getContext();
        imageView = getView().findViewById(R.id.img);
        tvUser = getView().findViewById(R.id.tv_logged_user);
        tvDate = getView().findViewById(R.id.tv_date);
        tvZona = getView().findViewById(R.id.tv_zona);

        tvUser.setText(SessionManager.getsInstance().getLoggedUser().getUser());
        tvDate.setText(homeActivity.getDate());
        if (homeActivity.getZonaPrestamo() == null){
            tvZona.setVisibility(View.INVISIBLE);
        } else{
            tvZona.setVisibility(View.VISIBLE);
            tvZona.setText(homeActivity.getZonaPrestamo().getName());
        }

        buttonNext = getView().findViewById(R.id.btn_next);
        buttonRotate = getView().findViewById(R.id.btn_rotate);
        buttonBack = getView().findViewById(R.id.back_button);
        imageView.setImageBitmap(homeActivity.getBitmapEquipo());
        buttonNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.setUriImagenEquipo(saveImage(homeActivity.getBitmapEquipo()));
                Fragment fragment;
                if (homeActivity.getZonaPrestamo() == null){
                    fragment = new RecepcionSummaryFragment();
                }else {
                    fragment = new PrestamoSummaryFragment();
                }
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

        buttonRotate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                float rotation = imageView.getRotation();
                if (rotation != 360){
                    rotation = rotation + 90;
                } else {
                    rotation = 90;
                }
                imageView.setRotation(rotation);
                homeActivity.setRotationAngle(rotation);
            }
        });
    }

    public String saveImage(Bitmap myBitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        myBitmap.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        File wallpaperDirectory = new File(storageDir + IMAGE_DIRECTORY);
        // have the object build the directory structure, if needed.

        if (!wallpaperDirectory.exists()) {
            Log.d("dirrrrrr", " " + wallpaperDirectory.mkdirs());
            wallpaperDirectory.mkdirs();
        }

        try {
            File file = new File(wallpaperDirectory, imageFileName);
            file.createNewFile();   //give read write permission
            FileOutputStream fo = new FileOutputStream(file);
            fo.write(bytes.toByteArray());
            MediaScannerConnection.scanFile(getContext(),
                    new String[]{file.getPath()},
                    new String[]{"image/jpeg"}, null);
            fo.close();
            Log.d("TAG", "File Saved::--->" + file.getAbsolutePath());
            homeActivity.setSafeToTakePicture(true);
            homeActivity.setPhotoFile(file);
            return file.getAbsolutePath();
        } catch (IOException e1) {
            e1.printStackTrace();
            homeActivity.setSafeToTakePicture(true);
        }
        homeActivity.setSafeToTakePicture(true);
        return null;
    }
}
