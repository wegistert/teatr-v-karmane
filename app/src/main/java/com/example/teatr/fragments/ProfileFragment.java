package com.example.teatr.fragments;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.teatr.HelpSupportActivity;
import com.example.teatr.LoginActivity;
import com.example.teatr.NotificationsActivity;
import com.example.teatr.PaymentCardsActivity;
import com.example.teatr.R;
import com.example.teatr.SupabaseClient;
import com.example.teatr.api.SupabaseApi;
import com.example.teatr.models.User;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private CircleImageView ivAvatar;
    private TextView tvName;
    private TextView tvEmail;
    private ImageButton btnChangeAvatar;
    private ImageButton btnEditName;
    private Button btnLogout;

    private SupabaseApi api;
    private String userId;
    private SharedPreferences prefs;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        saveImageToInternalStorage(selectedImageUri);
                    }
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ivAvatar = view.findViewById(R.id.iv_avatar);
        tvName = view.findViewById(R.id.tv_name);
        tvEmail = view.findViewById(R.id.tv_email);
        btnChangeAvatar = view.findViewById(R.id.btn_change_avatar);
        btnEditName = view.findViewById(R.id.btn_edit_name);
        btnLogout = view.findViewById(R.id.btn_logout);

        prefs = requireActivity().getSharedPreferences("app_prefs", Activity.MODE_PRIVATE);
        userId = prefs.getString("user_id", null);

        if (userId == null) {
            Toast.makeText(getContext(), "Ошибка авторизации. Войдите заново.", Toast.LENGTH_SHORT).show();
            logout();
            return;
        }

        api = SupabaseClient.getInstance(requireContext()).getApi();

        loadCachedProfile();
        loadUserProfile();

        btnChangeAvatar.setOnClickListener(v -> openImagePicker());
        btnEditName.setOnClickListener(v -> showEditNameDialog());
        btnLogout.setOnClickListener(v -> logout());
        if (com.example.teatr.BuildConfig.DEMO) {
            btnLogout.setVisibility(View.GONE);
            view.findViewById(R.id.menu_payment_card).setVisibility(View.GONE);
        }

        view.findViewById(R.id.menu_payment_card).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), PaymentCardsActivity.class)));
        view.findViewById(R.id.menu_notifications).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));

        View menuFavorites = view.findViewById(R.id.menu_push_settings);
        if (menuFavorites != null) {
            menuFavorites.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(), FavoritesActivity.class)));
        } else {
            Log.e("Profile", "menu_favorites not found in layout");
        }

        view.findViewById(R.id.menu_help).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), HelpSupportActivity.class)));
    }

    private void loadCachedProfile() {
        String cachedName = prefs.getString("user_name", null);
        String cachedEmail = prefs.getString("user_email", null);
        String avatarPath = prefs.getString("avatar_path", null);

        if (cachedName != null && !cachedName.trim().isEmpty()) {
            tvName.setText(cachedName);
        }
        if (cachedEmail != null && !cachedEmail.trim().isEmpty()) {
            tvEmail.setText(cachedEmail);
        }
        if (avatarPath != null) {
            File avatarFile = new File(avatarPath);
            if (avatarFile.exists()) {
                ivAvatar.setImageURI(Uri.fromFile(avatarFile));
            } else {
                prefs.edit().remove("avatar_path").apply();
            }
        }
    }

    private void loadUserProfile() {
        String token = SupabaseClient.getInstance(requireContext()).getAccessToken();
        if (token == null) {
            Toast.makeText(getContext(), "Токен отсутствует. Повторите вход.", Toast.LENGTH_SHORT).show();
            logout();
            return;
        }

        if (userId == null) {
            Toast.makeText(getContext(), "ID пользователя не найден.", Toast.LENGTH_SHORT).show();
            logout();
            return;
        }

        Call<List<User>> call = api.getUserById(
                SupabaseClient.getAnonKey(),
                "Bearer " + token,
                "eq." + userId
        );

        call.enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (!isAdded()) {
                    return;
                }

                if (!response.isSuccessful()) {
                    Toast.makeText(getContext(), "Ошибка загрузки профиля: " + response.code(), Toast.LENGTH_LONG).show();
                    return;
                }

                List<User> users = response.body();
                if (users == null || users.isEmpty()) {
                    Toast.makeText(getContext(), "Пользователь не найден", Toast.LENGTH_SHORT).show();
                    return;
                }

                User user = users.get(0);
                String userName = user.getUsername() != null ? user.getUsername() : "Пользователь";
                String userEmail = user.getEmail() != null ? user.getEmail() : "email не указан";

                tvName.setText(userName);
                tvEmail.setText(userEmail);

                prefs.edit()
                        .putString("user_name", userName)
                        .putString("user_email", userEmail)
                        .apply();
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                if (!isAdded()) {
                    return;
                }
                Log.e("ProfileFragment", "Сетевая ошибка", t);
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showEditNameDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        builder.setTitle("Редактировать имя");

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_name, null);
        TextInputEditText etName = dialogView.findViewById(R.id.et_name);
        etName.setText(tvName.getText().toString());

        builder.setView(dialogView);
        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String newName = etName.getText() == null ? "" : etName.getText().toString().trim();
            if (newName.isEmpty()) {
                Toast.makeText(getContext(), "Имя не может быть пустым", Toast.LENGTH_SHORT).show();
                return;
            }
            updateUserName(newName);
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void updateUserName(String newName) {
        String token = SupabaseClient.getInstance(requireContext()).getAccessToken();
        if (token == null || userId == null) {
            Toast.makeText(getContext(), "Не удалось обновить имя.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("username", newName);

        Call<Void> call = api.updateUser(
                SupabaseClient.getAnonKey(),
                "Bearer " + token,
                "return=minimal",
                "eq." + userId,
                updates
        );
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (!isAdded()) {
                    return;
                }
                if (response.isSuccessful()) {
                    tvName.setText(newName);
                    prefs.edit().putString("user_name", newName).apply();
                    Toast.makeText(getContext(), "Имя обновлено", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Ошибка обновления имени: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                if (!isAdded()) {
                    return;
                }
                Log.e("ProfileFragment", "Сетевая ошибка при обновлении имени", t);
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void saveImageToInternalStorage(Uri imageUri) {
        try {
            String oldAvatarPath = prefs.getString("avatar_path", null);
            File file = new File(requireContext().getFilesDir(), "profile_avatar.jpg");

            try (InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
                 OutputStream outputStream = new FileOutputStream(file, false)) {
                if (inputStream == null) {
                    Toast.makeText(getContext(), "Не удалось открыть фото", Toast.LENGTH_SHORT).show();
                    return;
                }

                byte[] buffer = new byte[8192];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
            }

            if (oldAvatarPath != null && !oldAvatarPath.equals(file.getAbsolutePath())) {
                File oldAvatarFile = new File(oldAvatarPath);
                if (oldAvatarFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    oldAvatarFile.delete();
                }
            }

            String avatarPath = file.getAbsolutePath();
            prefs.edit().putString("avatar_path", avatarPath).apply();
            ivAvatar.setImageURI(Uri.fromFile(file));
            Toast.makeText(getContext(), "Фото профиля обновлено", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("ProfileFragment", "Ошибка сохранения фото", e);
            Toast.makeText(getContext(), "Ошибка сохранения фото", Toast.LENGTH_SHORT).show();
        }
    }

    private void logout() {
        SupabaseClient.getInstance(requireContext()).clearSession();
        prefs.edit().clear().apply();
        startActivity(new Intent(getActivity(), LoginActivity.class));
        requireActivity().finish();
        Toast.makeText(getContext(), "Вы вышли из системы", Toast.LENGTH_SHORT).show();
    }
}
