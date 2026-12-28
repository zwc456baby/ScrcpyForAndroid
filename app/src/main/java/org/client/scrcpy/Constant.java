package org.client.scrcpy;


public class Constant {

    public static final String AUDIO_FORWARD = "enable_audio_forward";
    public static final String CONTROL_NAV = "control_nav";
    public static final String CONTROL_NO = "no_control";
    public static final String CONTROL_REMOTE_ADDR = "control_remote_addr";

    public static final String PREFERENCE_SPINNER_RESOLUTION = "spinner_resolution";
    public static final String PREFERENCE_SPINNER_BITRATE = "spinner_bitrate";

  /** Index of the "Auto" entry in {@code options_resolution_values}. */
    public static final int RESOLUTION_AUTO_INDEX = 0;

    public static final String PREFERENCE_SPINNER_DELAY = "delay_control";
    public static final String PREFERENCE_SPINNER_CODEC = "spinner_video_codec";
    public static final String PREFERENCE_SPINNER_FPS = "spinner_video_fps";
    public static final String PREFERENCE_VIDEO_ENCODER = "video_encoder";

    public static final String HISTORY_LIST_KEY = "history_list_key";
    public static final String USER_ID = "user_id";

    // Per-device profiles (JSON array of DeviceProfile + currently selected id)
    public static final String DEVICE_PROFILES_KEY = "device_profiles";
    public static final String ACTIVE_PROFILE_ID_KEY = "active_device_profile_id";

}
