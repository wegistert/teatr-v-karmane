package com.example.teatr;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.teatr.fragments.PosterFragment;
import com.example.teatr.fragments.ProfileFragment;
import com.example.teatr.fragments.TicketsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_tickets) loadFragment(new TicketsFragment());
            else if (id == R.id.nav_profile) loadFragment(new ProfileFragment());
            else loadFragment(new PosterFragment());
            return true;
        });
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(getIntent().getBooleanExtra("show_tickets", false)
                    ? R.id.nav_tickets : R.id.nav_poster);
        }
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (BuildConfig.DEMO) return false;
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            SupabaseClient.getInstance(this).clearSession();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            Toast.makeText(this, "Вы вышли", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
