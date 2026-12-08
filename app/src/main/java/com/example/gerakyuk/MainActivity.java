package com.example.gerakyuk;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.time.LocalDate;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    static final int REQUEST_NEW_SCHEDULE = 1;

    private DrawerLayout drawer;
    private NavigationView navView;
    private ViewPager2 pager;
    private TextView progressValue, progressHint;
    private LinearProgressIndicator progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawer = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.drawer_open, R.string.drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        navView = findViewById(R.id.nav_view);
        navView.setNavigationItemSelectedListener(this::onDrawerItemSelected);

        progressValue = findViewById(R.id.progress_value);
        progressHint = findViewById(R.id.progress_hint);
        progressBar = findViewById(R.id.progress_bar);

        pager = findViewById(R.id.pager);
        String[] tabTitles = getResources().getStringArray(R.array.tabs);
        pager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return ScheduleListFragment.newInstance(position);
            }

            @Override
            public int getItemCount() {
                return tabTitles.length;
            }
        });
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        new TabLayoutMediator(tabLayout, pager, (tab, position) -> tab.setText(tabTitles[position])).attach();

        ExtendedFloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v -> openNewSchedule());

        OnBackPressedCallback closeDrawer = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                drawer.closeDrawer(GravityCompat.START);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, closeDrawer);
        drawer.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
                closeDrawer.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                closeDrawer.setEnabled(false);
            }
        });
    }

    @SuppressWarnings("deprecation")
    void openNewSchedule() {
        startActivityForResult(new Intent(this, EditScheduleActivity.class), REQUEST_NEW_SCHEDULE);
    }

    @SuppressWarnings("deprecation")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_NEW_SCHEDULE && resultCode == RESULT_OK && data != null) {
            Schedule saved = ScheduleRepository.get().find(data.getIntExtra(EditScheduleActivity.EXTRA_SCHEDULE_ID, 0));
            if (saved == null) return;
            Log.d(TAG, "Jadwal baru tersimpan: " + saved.exerciseId + " " + saved.start);
            Toast.makeText(this, getString(R.string.schedule_saved, saved.exercise().name), Toast.LENGTH_SHORT).show();
            pager.setCurrentItem(ScheduleRepository.FILTER_UPCOMING);
        }
    }

    void onSchedulesChanged() {
        updateWeeklyProgress();
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof ScheduleListFragment) ((ScheduleListFragment) fragment).refresh();
        }
    }

    private void updateWeeklyProgress() {
        int minutes = ScheduleRepository.get().weeklyMinutes(LocalDate.now());
        int target = ScheduleRepository.WEEKLY_TARGET_MINUTES;
        progressValue.setText(getString(R.string.progress_value, minutes, target));
        progressBar.setProgressCompat(ScheduleRepository.weeklyPercent(minutes), true);
        progressHint.setText(minutes >= target ? getString(R.string.progress_reached)
                : getString(R.string.progress_remaining, target - minutes));
    }

    private boolean onDrawerItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_new) {
            openNewSchedule();
        } else if (id == R.id.nav_place) {
            Intents.findPlace(this, getString(R.string.place_query_default));
        } else if (id == R.id.nav_who) {
            Intents.openWeb(this, getString(R.string.who_url));
        } else if (id == R.id.nav_about) {
            startActivity(new Intent(this, AboutActivity.class));
        }
        drawer.closeDrawer(GravityCompat.START);
        return id == R.id.nav_schedule;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_weight) {
            showWeightDialog();
            return true;
        } else if (id == R.id.action_clear_done) {
            confirmClearDone();
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showWeightDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_weight, null);
        EditText edit = view.findViewById(R.id.edit_weight);
        edit.setText(String.format(Locale.US, "%.0f", ScheduleRepository.get().getWeight()));
        edit.selectAll();
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.weight_title)
                .setMessage(R.string.weight_message)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setOnClickListener(v -> {
                double kg;
                try {
                    kg = Double.parseDouble(edit.getText().toString().trim().replace(',', '.'));
                } catch (NumberFormatException e) {
                    kg = Double.NaN;
                }
                if (!ScheduleRepository.get().setWeight(kg)) {
                    edit.setError(getString(R.string.error_weight,
                            (int) ScheduleRepository.MIN_WEIGHT, (int) ScheduleRepository.MAX_WEIGHT));
                    return;
                }
                Log.d(TAG, "Berat badan diubah: " + kg);
                Toast.makeText(this, R.string.weight_saved, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                onSchedulesChanged();
            });
        });
        dialog.show();
        edit.requestFocus();
    }

    private void confirmClearDone() {
        if (ScheduleRepository.get().list(ScheduleRepository.FILTER_DONE).isEmpty()) {
            Toast.makeText(this, R.string.no_done, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.clear_done)
                .setMessage(R.string.clear_done_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    int count = ScheduleRepository.get().clearDone();
                    Log.d(TAG, "Riwayat dihapus: " + count);
                    onSchedulesChanged();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        updateWeeklyProgress();
        navView.setCheckedItem(R.id.nav_schedule);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }
}
