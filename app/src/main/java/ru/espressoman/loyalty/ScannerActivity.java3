package ru.espressoman.loyalty;
 
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Camera;
import android.os.Bundle;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.*;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
 
@SuppressWarnings("deprecation")
public class ScannerActivity extends Activity
        implements SurfaceHolder.Callback {
 
    private Camera camera;
    private SurfaceHolder holder;
    private boolean surfaceReady;
    private boolean finished;
    private TextView status;
    private final MultiFormatReader reader =
            new MultiFormatReader();
 
    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
 
        Map<DecodeHintType, Object> hints =
                new EnumMap<>(DecodeHintType.class);
 
        hints.put(DecodeHintType.POSSIBLE_FORMATS,
                Collections.singletonList(BarcodeFormat.QR_CODE));
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        reader.setHints(hints);
 
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff382c23);
 
        status = new TextView(this);
        status.setTextColor(0xffffffff);
        status.setTextSize(18);
        status.setPadding(16, 16, 16, 16);
        status.setText("Наведите камеру на QR-код гостя");
        root.addView(status);
 
        SurfaceView preview = new SurfaceView(this);
        root.addView(preview,
                new LinearLayout.LayoutParams(-1, 0, 1));
 
        Button cancel = new Button(this);
        cancel.setText("Отмена");
        cancel.setOnClickListener(v -> finish());
        root.addView(cancel);
 
        setContentView(root);
 
        holder = preview.getHolder();
        holder.addCallback(this);
 
        if (checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.CAMERA}, 101);
        }
    }
 
    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] results) {
 
        super.onRequestPermissionsResult(
                requestCode, permissions, results);
 
        if (requestCode == 101) {
            if (results.length > 0 &&
                    results[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                status.setText("Нет разрешения на использование камеры");
            }
        }
    }
 
    private void startCamera() {
        if (!surfaceReady || camera != null || finished ||
                checkSelfPermission(Manifest.permission.CAMERA)
                        != PackageManager.PERMISSION_GRANTED) {
            return;
        }
 
        try {
            int count = Camera.getNumberOfCameras();
 
            if (count == 0) {
                status.setText("Камера не обнаружена");
                return;
            }
 
            int selected = 0;
            Camera.CameraInfo info = new Camera.CameraInfo();
 
            for (int i = 0; i < count; i++) {
                Camera.getCameraInfo(i, info);
                if (info.facing == Camera.CameraInfo.CAMERA_FACING_BACK) {
                    selected = i;
                    break;
                }
            }
 
            camera = Camera.open(selected);
            Camera.getCameraInfo(selected, info);
 
            int rotation = getWindowManager()
                    .getDefaultDisplay().getRotation();
 
            int degrees = rotation == Surface.ROTATION_90 ? 90 :
                    rotation == Surface.ROTATION_180 ? 180 :
                    rotation == Surface.ROTATION_270 ? 270 : 0;
 
            int orientation;
 
            if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
                orientation = (360 -
                        (info.orientation + degrees) % 360) % 360;
            } else {
                orientation =
                        (info.orientation - degrees + 360) % 360;
            }
 
            camera.setDisplayOrientation(orientation);
 
            Camera.Parameters params = camera.getParameters();
            List<String> modes = params.getSupportedFocusModes();
 
            if (modes != null &&
                    modes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE)) {
                params.setFocusMode(
                        Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE);
            }
 
            camera.setParameters(params);
            camera.setPreviewDisplay(holder);
            camera.startPreview();
 
            status.setText("Наведите камеру на QR-код гостя");
            camera.setOneShotPreviewCallback(this::decodeFrame);
 
        } catch (Exception e) {
            releaseCamera();
            status.setText("Ошибка камеры: " + e.toString());
        }
    }
 
    private void decodeFrame(byte[] data, Camera source) {
        if (finished || camera != source) return;
 
        try {
            Camera.Size size =
                    source.getParameters().getPreviewSize();
 
            PlanarYUVLuminanceSource image =
                    new PlanarYUVLuminanceSource(
                            data, size.width, size.height,
                            0, 0, size.width, size.height, false);
 
            Result result = reader.decodeWithState(
                    new BinaryBitmap(new HybridBinarizer(image)));
 
            if (result != null) {
                String value = result.getText();
 
                try {
                    value = java.util.UUID.fromString(value.trim()).toString();
                } catch (IllegalArgumentException e) {
                    status.setText("Это не QR-код гостя Espresso Man");
                    return;
                }
 
                finished = true;
                Intent response = new Intent();
                response.putExtra("QR_RESULT", value);
                setResult(RESULT_OK, response);
                finish();
            }
 
        } catch (ReaderException ignored) {
        } catch (RuntimeException e) {
            status.setText("Ошибка распознавания: " + e.getMessage());
        } finally {
            reader.reset();
 
            if (!finished && camera == source) {
                try {
                    source.setOneShotPreviewCallback(this::decodeFrame);
                } catch (RuntimeException e) {
                    status.setText("Ошибка получения изображения");
                }
            }
        }
    }
 
    private void releaseCamera() {
        Camera old = camera;
        camera = null;
 
        if (old != null) {
            try {
                old.setPreviewCallback(null);
                old.stopPreview();
            } catch (Exception ignored) {
            }
 
            old.release();
        }
    }
 
    @Override
    public void surfaceCreated(SurfaceHolder h) {
        surfaceReady = true;
        startCamera();
    }
 
    @Override
    public void surfaceChanged(
            SurfaceHolder h, int format, int width, int height) {
        startCamera();
    }
 
    @Override
    public void surfaceDestroyed(SurfaceHolder h) {
        surfaceReady = false;
        releaseCamera();
    }
 
    @Override
    protected void onResume() {
        super.onResume();
        startCamera();
    }
 
    @Override
    protected void onPause() {
        releaseCamera();
        super.onPause();
    }
}
