package org.client.scrcpy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.client.scrcpy.model.DeviceProfile;
import org.client.scrcpy.utils.DeviceProfileStore;
import org.client.scrcpy.utils.Util;
import org.json.JSONObject;

import java.util.List;

/**
 * Manage named per-device connection profiles.
 * Selecting a profile returns its id to MainActivity, which applies it to the UI.
 */
public class DeviceManagerActivity extends Activity {

    public static final String EXTRA_INITIAL_PROFILE = "initial_device_profile_json";
    public static final String EXTRA_SELECTED_PROFILE_ID = "selected_device_profile_id";

    private String initialProfileJson;
    private DeviceProfile editingProfile;
    private boolean editingNew = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_manager);
        Util.applyStatusBarInset(findViewById(R.id.app_header), 80,
                findViewById(R.id.main_scroll_view));

        Intent intent = getIntent();
        initialProfileJson = intent == null ? null : intent.getStringExtra(EXTRA_INITIAL_PROFILE);

        findViewById(R.id.button_add_profile).setOnClickListener(v -> {
            DeviceProfile seed = DeviceProfileStore.createFromDefaults(this);
            if (initialProfileJson != null) {
                try {
                    DeviceProfile current = new DeviceProfile(new JSONObject(initialProfileJson));
                    seed.setAddress(current.getAddress());
                    seed.setResolutionIndex(current.getResolutionIndex());
                    seed.setBitrateIndex(current.getBitrateIndex());
                    seed.setDelayIndex(current.getDelayIndex());
                    seed.setCodecIndex(current.getCodecIndex());
                    seed.setFpsIndex(current.getFpsIndex());
                    seed.setVideoEncoder(current.getVideoEncoder());
                    seed.setViewingMode(current.isViewingMode());
                    seed.setBottomControl(current.isBottomControl());
                    seed.setAudioForward(current.isAudioForward());
                } catch (Exception ignored) {
                }
            }
            showEdit(seed, true);
        });

        findViewById(R.id.button_save_profile).setOnClickListener(v -> saveEditingProfile());
        findViewById(R.id.button_cancel_profile).setOnClickListener(v -> showList());
        showList();
    }

    private void showList() {
        editingProfile = null;
        findViewById(R.id.layout_profile_edit).setVisibility(View.GONE);
        findViewById(R.id.layout_profile_list).setVisibility(View.VISIBLE);
        TextView title = findViewById(R.id.device_manager_title);
        title.setText(R.string.device_manager_title);

        LinearLayout container = findViewById(R.id.container_profile_list);
        container.removeAllViews();
        List<DeviceProfile> profiles = DeviceProfileStore.load(this);
        String activeId = DeviceProfileStore.getActiveId(this);
        findViewById(R.id.text_empty_profiles).setVisibility(
                profiles.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (final DeviceProfile profile : profiles) {
            View row = inflater.inflate(R.layout.item_device_profile, container, false);
            TextView nameView = row.findViewById(R.id.text_profile_name);
            TextView addressView = row.findViewById(R.id.text_profile_address);
            nameView.setText(profile.getDisplayName()
                    + (profile.getId().equals(activeId) ? "  ★" : ""));
            addressView.setText(profile.getAddress().isEmpty()
                    ? getString(R.string.action_start_usb)
                    : profile.getAddress());

            row.findViewById(R.id.button_profile_use).setOnClickListener(v -> {
                DeviceProfileStore.setActiveId(this, profile.getId());
                finishWithProfile(profile.getId());
            });
            row.findViewById(R.id.button_profile_edit).setOnClickListener(v ->
                    showEdit(profile, false));
            row.findViewById(R.id.button_profile_delete).setOnClickListener(v ->
                    confirmDelete(profile));
            container.addView(row);
        }
    }

    private void confirmDelete(final DeviceProfile profile) {
        new AlertDialog.Builder(this)
                .setMessage(getString(R.string.device_profile_delete_confirm, profile.getDisplayName()))
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    DeviceProfileStore.delete(this, profile.getId());
                    showList();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showEdit(DeviceProfile profile, boolean isNew) {
        editingProfile = profile;
        editingNew = isNew;
        findViewById(R.id.layout_profile_list).setVisibility(View.GONE);
        findViewById(R.id.layout_profile_edit).setVisibility(View.VISIBLE);
        TextView title = findViewById(R.id.device_manager_title);
        title.setText(isNew ? R.string.device_profile_add : R.string.device_profile_edit);

        ((EditText) findViewById(R.id.edit_profile_name)).setText(profile.getName());
        ((EditText) findViewById(R.id.edit_profile_address)).setText(profile.getAddress());
        ((EditText) findViewById(R.id.edit_profile_encoder)).setText(profile.getVideoEncoder());
        setupSpinner(R.id.spinner_profile_resolution, R.array.options_resolution_keys,
                profile.getResolutionIndex());
        setupSpinner(R.id.spinner_profile_bitrate, R.array.options_bitrate_keys,
                profile.getBitrateIndex());
        setupSpinner(R.id.spinner_profile_delay, R.array.options_delay_keys,
                profile.getDelayIndex());
        setupSpinner(R.id.spinner_profile_codec, R.array.options_codec_keys,
                profile.getCodecIndex());
        setupSpinner(R.id.spinner_profile_fps, R.array.options_fps_keys,
                profile.getFpsIndex());

        Switch viewing = findViewById(R.id.switch_profile_viewing);
        Switch nav = findViewById(R.id.switch_profile_nav);
        viewing.setChecked(profile.isViewingMode());
        nav.setChecked(profile.isBottomControl());
        nav.setEnabled(!profile.isViewingMode());
        viewing.setOnCheckedChangeListener((buttonView, isChecked) -> nav.setEnabled(!isChecked));
        ((Switch) findViewById(R.id.switch_profile_audio)).setChecked(profile.isAudioForward());
    }

    private void setupSpinner(int spinnerId, int entriesRes, int selection) {
        Spinner spinner = findViewById(spinnerId);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, entriesRes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(selection >= 0 && selection < adapter.getCount() ? selection : 0);
    }

    private void saveEditingProfile() {
        if (editingProfile == null) {
            return;
        }
        String name = ((EditText) findViewById(R.id.edit_profile_name)).getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, R.string.device_profile_name_required, Toast.LENGTH_SHORT).show();
            return;
        }
        editingProfile.setName(name);
        editingProfile.setAddress(((EditText) findViewById(R.id.edit_profile_address))
                .getText().toString().trim());
        editingProfile.setResolutionIndex(((Spinner) findViewById(R.id.spinner_profile_resolution))
                .getSelectedItemPosition());
        editingProfile.setBitrateIndex(((Spinner) findViewById(R.id.spinner_profile_bitrate))
                .getSelectedItemPosition());
        editingProfile.setDelayIndex(((Spinner) findViewById(R.id.spinner_profile_delay))
                .getSelectedItemPosition());
        editingProfile.setCodecIndex(((Spinner) findViewById(R.id.spinner_profile_codec))
                .getSelectedItemPosition());
        editingProfile.setFpsIndex(((Spinner) findViewById(R.id.spinner_profile_fps))
                .getSelectedItemPosition());
        editingProfile.setVideoEncoder(((EditText) findViewById(R.id.edit_profile_encoder))
                .getText().toString().trim());
        editingProfile.setViewingMode(((Switch) findViewById(R.id.switch_profile_viewing)).isChecked());
        editingProfile.setBottomControl(((Switch) findViewById(R.id.switch_profile_nav)).isChecked());
        editingProfile.setAudioForward(((Switch) findViewById(R.id.switch_profile_audio)).isChecked());

        DeviceProfileStore.upsert(this, editingProfile);
        if (editingNew) {
            DeviceProfileStore.setActiveId(this, editingProfile.getId());
            finishWithProfile(editingProfile.getId());
        } else {
            showList();
        }
    }

    private void finishWithProfile(String id) {
        Intent data = new Intent();
        data.putExtra(EXTRA_SELECTED_PROFILE_ID, id);
        setResult(RESULT_OK, data);
        finish();
    }
}
