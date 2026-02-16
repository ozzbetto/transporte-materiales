package com.app.miguel.prestamodesuelo;


import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.hardware.Camera;
import android.hardware.Camera.PictureCallback;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.*;
import com.app.miguel.prestamodesuelo.Recepcion.CameraPreview;

/**
 * A simple {@link Fragment} subclass.
 */
public class TakePhotoFragment extends Fragment {

    private Camera mCamera;
    private CameraPreview mPreview;
    private Handler mAutoFocusHandler;
    private PictureCallback mPicture;
    private ImageButton captureButton, switchCameraButton, flashButton;
    boolean flashOn = false;
    private Context myContext;
    private LinearLayout cameraPreview;
    private boolean cameraFront = false;
    private Bitmap bitmap;
    private BaseActivity homeActivity;
    private TextView buttonBack;


    public TakePhotoFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_take_photo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        getActivity().getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        myContext = getContext();
        homeActivity = (BaseActivity) getContext();

        mCamera =  Camera.open();
        mCamera.setDisplayOrientation(90);
        cameraPreview = getView().findViewById(R.id.cPreview);
        mPreview = new CameraPreview(myContext, mCamera);
        cameraPreview.addView(mPreview);

        captureButton = getView().findViewById(R.id.btnCam);
        mPicture = new PictureCallback() {
            @Override
            public void onPictureTaken(byte[] data, Camera camera) {
                bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                homeActivity.setBitmapEquipo(bitmap);
                Fragment fragment = new PreviewPhotoFragment();
                String tag = fragment.getClass().getSimpleName();
                FragmentManager manager = homeActivity.getSupportFragmentManager();
                FragmentTransaction ft = manager.beginTransaction();
                ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                ft.replace(R.id.container, fragment, tag);
                ft.addToBackStack(null);
                ft.commit();
            }
        };
        captureButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (homeActivity.isSafeToTakePicture()) {
                    mCamera.startPreview();
                    mCamera.takePicture(null, null, mPicture);
                    homeActivity.setSafeToTakePicture(false);
                }
            }
        });

        switchCameraButton = getView().findViewById(R.id.btnSwitch);
        switchCameraButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //get the number of cameras
                int camerasNumber = Camera.getNumberOfCameras();
                if (camerasNumber > 1) {
                    //release the old camera instance
                    //switch camera, from the front and the back and vice versa
                    releaseCamera();
                    chooseCamera();
                } else {

                }
            }
        });

        buttonBack = getView().findViewById(R.id.back_button);
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homeActivity.getSupportFragmentManager().popBackStackImmediate();
            }
        });

        RelativeLayout rlToolbar = getView().findViewById(R.id.rl_toolbar);
        rlToolbar.bringToFront();

        flashButton = getView().findViewById(R.id.btnFlash);
        flashButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Camera.Parameters parameters = mCamera.getParameters();
                if (flashOn) {
                    parameters.setFlashMode(Camera.Parameters.FLASH_MODE_OFF);
                    flashButton.setImageResource(R.drawable.ic_flash_off_24dp);
                    flashOn = false;
                } else {
                    parameters.setFlashMode(Camera.Parameters.FLASH_MODE_ON);
                    flashButton.setImageResource(R.drawable.ic_flash_on_24dp);
                    flashOn = true;
                }
                mCamera.setParameters(parameters);
            }
        });

        Camera.Parameters parametersFocus = mCamera.getParameters();
        parametersFocus.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE);
        mCamera.setParameters(parametersFocus);

        mCamera.startPreview();
        homeActivity.setSafeToTakePicture(true);
    }

    private int findFrontFacingCamera() {

        int cameraId = -1;
        // Search for the front facing camera
        int numberOfCameras = Camera.getNumberOfCameras();
        for (int i = 0; i < numberOfCameras; i++) {
            Camera.CameraInfo info = new Camera.CameraInfo();
            Camera.getCameraInfo(i, info);
            if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
                cameraId = i;
                cameraFront = true;
                break;
            }
        }
        return cameraId;

    }

    private int findBackFacingCamera() {
        int cameraId = -1;
        //Search for the back facing camera
        //get the number of cameras
        int numberOfCameras = Camera.getNumberOfCameras();
        //for every camera check
        for (int i = 0; i < numberOfCameras; i++) {
            Camera.CameraInfo info = new Camera.CameraInfo();
            Camera.getCameraInfo(i, info);
            if (info.facing == Camera.CameraInfo.CAMERA_FACING_BACK) {
                cameraId = i;
                cameraFront = false;
                break;

            }

        }
        return cameraId;
    }

    @Override
    public void onResume() {
        super.onResume();
        if(mCamera == null) {
            mCamera = Camera.open();
            mCamera.setDisplayOrientation(90);
            Camera.Parameters parameters = mCamera.getParameters();
            parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_AUTO);
            mCamera.setParameters(parameters);
            mPicture = new PictureCallback() {
                @Override
                public void onPictureTaken(byte[] data, Camera camera) {
                    bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                    homeActivity.setBitmapEquipo(bitmap);
                    Fragment fragment = new PreviewPhotoFragment();
                    String tag = fragment.getClass().getSimpleName();
                    FragmentManager manager = homeActivity.getSupportFragmentManager();
                    FragmentTransaction ft = manager.beginTransaction();
                    ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                    ft.replace(R.id.container, fragment, tag);
                    ft.addToBackStack(null);
                    ft.commit();
                }
            };
            mPreview.refreshCamera(mCamera);
            Log.d("nu", "null");
        }else {
            Log.d("nu","no null");
        }
    }

    public void chooseCamera() {
        //if the camera preview is the front
        if (cameraFront) {
            int cameraId = findBackFacingCamera();
            if (cameraId >= 0) {
                //open the backFacingCamera
                //set a picture callback
                //refresh the preview

                mCamera = Camera.open(cameraId);
                mCamera.setDisplayOrientation(90);
                mPicture = new PictureCallback() {
                    @Override
                    public void onPictureTaken(byte[] data, Camera camera) {
                        bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                        homeActivity.setBitmapEquipo(bitmap);
                        Fragment fragment = new PreviewPhotoFragment();
                        String tag = fragment.getClass().getSimpleName();
                        FragmentManager manager = homeActivity.getSupportFragmentManager();
                        FragmentTransaction ft = manager.beginTransaction();
                        ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                        ft.replace(R.id.container, fragment, tag);
                        ft.addToBackStack(null);
                        ft.commit();
                    }
                };
                mPreview.refreshCamera(mCamera);
                homeActivity.setSafeToTakePicture(true);
            }
        } else {
            int cameraId = findFrontFacingCamera();
            if (cameraId >= 0) {
                //open the backFacingCamera
                //set a picture callback
                //refresh the preview
                mCamera = Camera.open(cameraId);
                mCamera.setDisplayOrientation(90);
                mPicture = new PictureCallback() {
                    @Override
                    public void onPictureTaken(byte[] data, Camera camera) {
                        bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                        homeActivity.setBitmapEquipo(bitmap);
                        Fragment fragment = new PreviewPhotoFragment();
                        String tag = fragment.getClass().getSimpleName();
                        FragmentManager manager = homeActivity.getSupportFragmentManager();
                        FragmentTransaction ft = manager.beginTransaction();
                        ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                        ft.replace(R.id.container, fragment, tag);
                        ft.addToBackStack(null);
                        ft.commit();
                    }
                };
                mPreview.refreshCamera(mCamera);
                homeActivity.setSafeToTakePicture(true);
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        //when on Pause, release camera in order to be used from other applications
        releaseCamera();
    }

    private void releaseCamera() {
        // stop and release camera
        if (mCamera != null) {
            mCamera.stopPreview();
            mCamera.setPreviewCallback(null);
            mCamera.release();
            mCamera = null;
            homeActivity.setSafeToTakePicture(false);
        }
    }

    private PictureCallback getPictureCallback() {
        PictureCallback picture = new PictureCallback() {
            @Override
            public void onPictureTaken(byte[] data, Camera camera) {
                bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                homeActivity.setBitmapEquipo(bitmap);
                Fragment fragment = new PreviewPhotoFragment();
                String tag = fragment.getClass().getSimpleName();
                FragmentManager manager = homeActivity.getSupportFragmentManager();
                FragmentTransaction ft = manager.beginTransaction();
                ft.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right);
                ft.replace(R.id.container, fragment, tag);
                ft.addToBackStack(null);
                ft.commit();
            }
        };
        return picture;
    }
}
