package org.client.scrcpy.utils;

import android.content.Context;

import org.client.scrcpy.Constant;
import org.client.scrcpy.model.DeviceProfile;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores device profiles as a JSON array in the existing SharedPreferences file.
 */
public final class DeviceProfileStore {

    private DeviceProfileStore() {
    }

    public static List<DeviceProfile> load(Context context) {
        List<DeviceProfile> profiles = new ArrayList<>();
        String raw = PreUtils.get(context, Constant.DEVICE_PROFILES_KEY, "");
        if (raw == null || raw.trim().isEmpty()) {
            return profiles;
        }
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj != null) {
                    profiles.add(new DeviceProfile(obj));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return profiles;
    }

    public static void save(Context context, List<DeviceProfile> profiles) {
        JSONArray array = new JSONArray();
        if (profiles != null) {
            for (DeviceProfile profile : profiles) {
                try {
                    array.put(profile.toJson());
                } catch (Exception ignored) {
                }
            }
        }
        PreUtils.put(context, Constant.DEVICE_PROFILES_KEY, array.toString());
    }

    public static String getActiveId(Context context) {
        return PreUtils.get(context, Constant.ACTIVE_PROFILE_ID_KEY, "");
    }

    public static void setActiveId(Context context, String id) {
        PreUtils.put(context, Constant.ACTIVE_PROFILE_ID_KEY, id == null ? "" : id);
    }

    public static DeviceProfile getActive(Context context) {
        String id = getActiveId(context);
        if (id == null || id.isEmpty()) {
            return null;
        }
        for (DeviceProfile profile : load(context)) {
            if (id.equals(profile.getId())) {
                return profile;
            }
        }
        return null;
    }

    public static void upsert(Context context, DeviceProfile profile) {
        if (profile == null) {
            return;
        }
        List<DeviceProfile> profiles = load(context);
        boolean found = false;
        for (int i = 0; i < profiles.size(); i++) {
            if (profile.getId().equals(profiles.get(i).getId())) {
                profiles.set(i, profile);
                found = true;
                break;
            }
        }
        if (!found) {
            profiles.add(profile);
        }
        save(context, profiles);
    }

    public static void delete(Context context, String id) {
        if (id == null || id.isEmpty()) {
            return;
        }
        List<DeviceProfile> remaining = new ArrayList<>();
        for (DeviceProfile profile : load(context)) {
            if (!id.equals(profile.getId())) {
                remaining.add(profile);
            }
        }
        save(context, remaining);
        if (id.equals(getActiveId(context))) {
            setActiveId(context, "");
        }
    }

    /** Find a profile by exact address or by host (ignoring an optional port). */
    public static DeviceProfile findByAddress(Context context, String address) {
        String target = normalize(address);
        if (target.isEmpty()) {
            return null;
        }
        String targetHost = normalize(DeviceProfile.hostOf(address));
        for (DeviceProfile profile : load(context)) {
            String profileAddress = normalize(profile.getAddress());
            if (profileAddress.isEmpty()) {
                continue;
            }
            if (profileAddress.equals(target)) {
                return profile;
            }
            if (!targetHost.isEmpty() && targetHost.equals(normalize(DeviceProfile.hostOf(profile.getAddress())))) {
                return profile;
            }
        }
        return null;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    /** Build a new profile seeded from the current global preferences (default template). */
    public static DeviceProfile createFromDefaults(Context context) {
        DeviceProfile profile = new DeviceProfile();
        profile.setAddress(PreUtils.get(context, Constant.CONTROL_REMOTE_ADDR, ""));
        profile.setResolutionIndex(PreUtils.get(context, Constant.PREFERENCE_SPINNER_RESOLUTION, 0));
        profile.setBitrateIndex(PreUtils.get(context, Constant.PREFERENCE_SPINNER_BITRATE, 0));
        profile.setDelayIndex(PreUtils.get(context, Constant.PREFERENCE_SPINNER_DELAY, 0));
        profile.setCodecIndex(PreUtils.get(context, Constant.PREFERENCE_SPINNER_CODEC, 0));
        profile.setFpsIndex(PreUtils.get(context, Constant.PREFERENCE_SPINNER_FPS, 0));
        profile.setVideoEncoder(PreUtils.get(context, Constant.PREFERENCE_VIDEO_ENCODER, ""));
        profile.setViewingMode(PreUtils.get(context, Constant.CONTROL_NO, false));
        profile.setBottomControl(PreUtils.get(context, Constant.CONTROL_NAV, false));
        profile.setAudioForward(PreUtils.get(context, Constant.AUDIO_FORWARD, true));
        return profile;
    }
}
