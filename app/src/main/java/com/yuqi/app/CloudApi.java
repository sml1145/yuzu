package com.yuqi.app;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

/**
 * 云端数据面客户端：直接走 WorkBuddy 云服务的 PostgREST REST 与 RPC。
 * 头 x-wb-webapp-access-key 携带 publishableKey 标识应用；数据面无需会话即可读写（anon 角色）。
 */
public class CloudApi {
    private static final String TAG = "CloudApi";

    public static final String ENDPOINT = "https://yuqi-app.app.workbuddy.host";
    public static final String PUBLISHABLE_KEY = "wbpk_7XApQAUcgqc23gI3WeYfp1_JgSgCU4eohEN28MDcZSxmN7HNglyR731";
    private static final String DB = ENDPOINT + "/.cloud/database/rest";

    public interface ProgressListener {
        void onProgress(long done, long total);
    }

    // ---------- HTTP 基础 ----------

    private static HttpURLConnection open(String url, String method) throws IOException {
        URL u = new URL(url);
        HttpURLConnection c = (HttpURLConnection) u.openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(15000);
        c.setReadTimeout(120000);
        c.setRequestProperty("x-wb-webapp-access-key", PUBLISHABLE_KEY);
        c.setRequestProperty("Accept", "application/json");
        c.setRequestProperty("User-Agent", "YuqiApp/1.0");
        if ("POST".equals(method) || "PATCH".equals(method)) {
            c.setRequestProperty("Content-Type", "application/json");
            c.setDoOutput(true);
        }
        return c;
    }

    private static String readStream(InputStream in) throws IOException {
        if (in == null) return "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        return out.toString("UTF-8");
    }

    private static String get(String path) throws IOException {
        HttpURLConnection c = open(DB + path, "GET");
        int code = c.getResponseCode();
        InputStream in = (code >= 200 && code < 300) ? c.getInputStream() : c.getErrorStream();
        String body = readStream(in);
        c.disconnect();
        if (code >= 400) throw new IOException("HTTP " + code + ": " + body);
        return body;
    }

    private static String post(String path, String json) throws IOException {
        HttpURLConnection c = open(DB + path, "POST");
        c.setRequestProperty("Prefer", "return=representation");
        OutputStream os = c.getOutputStream();
        os.write(json.getBytes("UTF-8"));
        os.flush();
        os.close();
        int code = c.getResponseCode();
        InputStream in = (code >= 200 && code < 300) ? c.getInputStream() : c.getErrorStream();
        String body = readStream(in);
        c.disconnect();
        if (code >= 400) throw new IOException("HTTP " + code + ": " + body);
        return body;
    }

    /** RPC 调用：函数返回 json 对象；兼容单对象与数组两种返回形态。 */
    private static JSONObject rpc(String fn, JSONObject params) throws Exception {
        String body = post("/rpc/" + fn, params.toString()).trim();
        if (body.startsWith("[")) {
            JSONArray arr = new JSONArray(body);
            if (arr.length() == 0) throw new Exception("服务返回为空");
            return arr.getJSONObject(0);
        }
        return new JSONObject(body);
    }

    private static String enc(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    // ---------- 账号 ----------

    public static JSONObject register(String username, String hash, String salt) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        p.put("p_password_hash", hash);
        p.put("p_salt", salt);
        return rpc("register_user", p);
    }

    public static JSONObject getSalt(String username) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        return rpc("get_user_salt", p);
    }

    public static JSONObject login(String username, String hash) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        p.put("p_password_hash", hash);
        return rpc("login_user", p);
    }

    public static JSONObject unlockPlanner(String username, String code) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        p.put("p_code", code);
        return rpc("unlock_planner", p);
    }

    // ---------- 作品 ----------

    public static JSONObject toggleFavorite(String username, long workId) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        p.put("p_work_id", workId);
        return rpc("toggle_favorite", p);
    }

    public static JSONObject randomRecommend(String username) throws Exception {
        return randomRecommend(username, null);
    }

    /** 随机推荐未收藏作品；exclude 为逗号分隔的作品 id，用于「换一张不重复」。 */
    public static JSONObject randomRecommend(String username, String exclude) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        if (exclude != null && !exclude.isEmpty()) p.put("p_exclude", exclude);
        return rpc("get_random_unfavorited", p);
    }

    public static JSONObject reviewWork(String username, long workId, boolean approve) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        p.put("p_work_id", workId);
        p.put("p_approve", approve);
        return rpc("review_work", p);
    }

    public static JSONObject uploadWork(String username, String title, String imageB64, String thumbB64) throws Exception {
        JSONObject p = new JSONObject();
        p.put("username", username);
        p.put("title", title);
        p.put("image_base64", imageB64);
        p.put("thumb_base64", thumbB64);
        p.put("status", "pending");
        String body = post("/works", p.toString()).trim();
        if (body.startsWith("[")) {
            JSONArray arr = new JSONArray(body);
            return arr.length() > 0 ? arr.getJSONObject(0) : new JSONObject();
        }
        return body.isEmpty() ? new JSONObject() : new JSONObject(body);
    }

    /** 删除作品（仅作者本人或策划）。 */
    public static JSONObject deleteWork(String username, long workId) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        p.put("p_work_id", workId);
        return rpc("delete_work", p);
    }

    private static final String WORK_FIELDS = "id,username,title,status,favorite_count,thumb_base64";

    /** 排行榜：已通过审核的作品，按收藏数降序。 */
    public static JSONArray getApprovedWorks() throws Exception {
        return new JSONArray(get("/works?select=" + WORK_FIELDS + "&status=eq.approved&order=favorite_count.desc,id.desc"));
    }

    /** 待审核作品（策划可见）。 */
    public static JSONArray getPendingWorks() throws Exception {
        return new JSONArray(get("/works?select=" + WORK_FIELDS + "&status=eq.pending&order=created_at.desc"));
    }

    /** 我的作品。 */
    public static JSONArray getMyWorks(String username) throws Exception {
        return new JSONArray(get("/works?select=" + WORK_FIELDS + "&username=eq." + enc(username) + "&order=created_at.desc"));
    }

    /** 单张作品全图。 */
    public static JSONObject getWorkFull(long id) throws Exception {
        String body = get("/works?select=id,username,title,status,favorite_count,image_base64&id=eq." + id).trim();
        JSONArray arr = new JSONArray(body);
        if (arr.length() == 0) throw new Exception("作品不存在");
        return arr.getJSONObject(0);
    }

    /** 我收藏的作品：先取收藏的 work_id，再批量取作品。 */
    public static JSONArray getFavoriteWorks(String username) throws Exception {
        JSONArray favs = new JSONArray(get("/favorites?select=work_id&username=eq." + enc(username) + "&order=created_at.desc"));
        if (favs.length() == 0) return new JSONArray();
        StringBuilder ids = new StringBuilder();
        for (int i = 0; i < favs.length(); i++) {
            if (i > 0) ids.append(",");
            ids.append(favs.getJSONObject(i).getLong("work_id"));
        }
        return new JSONArray(get("/works?select=" + WORK_FIELDS + "&id=in.(" + ids + ")&order=favorite_count.desc"));
    }

    // ---------- 版本与更新 ----------

    /** 轻量版本查询（不带 APK）。 */
    public static String getCloudVersion() throws Exception {
        String body = get("/app_config?select=value&key=eq.version").trim();
        JSONArray arr = new JSONArray(body);
        if (arr.length() == 0) return null;
        return arr.getJSONObject(0).optString("value");
    }

    /** 下载 APK（base64 存储），带进度回调。返回 base64 字符串。 */
    public static String downloadApkBase64(ProgressListener listener) throws Exception {
        HttpURLConnection c = open(DB + "/app_config?select=value&key=eq.apk_base64", "GET");
        int code = c.getResponseCode();
        int total = c.getContentLength();
        InputStream in = (code >= 200 && code < 300) ? c.getInputStream() : c.getErrorStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[65536];
        int n, acc = 0;
        while ((n = in.read(buf)) > 0) {
            out.write(buf, 0, n);
            acc += n;
            if (listener != null && total > 0) listener.onProgress(acc, total);
        }
        in.close();
        c.disconnect();
        if (code >= 400) throw new IOException("HTTP " + code);
        JSONArray arr = new JSONArray(out.toString("UTF-8"));
        if (arr.length() == 0) throw new IOException("无更新包");
        return arr.getJSONObject(0).optString("value");
    }

    // ---------- 用户 / 关注 / 私信 / 头像 ----------

    /** 策划（官方）账号信息，用于个人页底部卡片。 */
    public static JSONObject getPlanner(String viewer) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_viewer", viewer);
        return rpc("get_planner", p);
    }

    /** 用户主页信息：头像 / 粉丝数 / 关注数 / 是否已关注。 */
    public static JSONObject getUserProfile(String viewer, String username) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_viewer", viewer);
        p.put("p_username", username);
        return rpc("get_user_profile", p);
    }

    /** 关注 / 取消关注。 */
    public static JSONObject toggleFollow(String follower, String following) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_follower", follower);
        p.put("p_following", following);
        return rpc("toggle_follow", p);
    }

    private static JSONArray listOf(JSONObject r) {
        JSONArray arr = r.optJSONArray("list");
        return arr == null ? new JSONArray() : arr;
    }

    /** 我关注的人。 */
    public static JSONArray getFollowingList(String username) throws Exception {
        return listOf(rpc("get_following_list", new JSONObject().put("p_username", username)));
    }

    /** 关注我的人（粉丝）。 */
    public static JSONArray getFollowerList(String username) throws Exception {
        return listOf(rpc("get_follower_list", new JSONObject().put("p_username", username)));
    }

    /** 更新头像（base64，客户端已压缩到较小尺寸）。 */
    public static JSONObject updateAvatar(String username, String avatarBase64) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        p.put("p_avatar_base64", avatarBase64);
        return rpc("update_avatar", p);
    }

    /** 发送私信。 */
    public static JSONObject sendMessage(String sender, String receiver, String content) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_sender", sender);
        p.put("p_receiver", receiver);
        p.put("p_content", content);
        return rpc("send_message", p);
    }

    /** 某用户的所有作品（用于作者主页）。 */
    public static JSONArray getUserWorks(String username) throws Exception {
        return getMyWorks(username);
    }

    /** 两人的私信记录（时间正序）。 */
    public static JSONArray getMessagesBetween(String a, String b) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_a", a);
        p.put("p_b", b);
        return listOf(rpc("get_messages_between", p));
    }

    /** 会话列表：每个私信对象 + 最后一条 + 未读数。 */
    public static JSONArray getConversations(String username) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_username", username);
        return listOf(rpc("get_conversations", p));
    }

    /** 标记某发送者发来的消息为已读。 */
    public static JSONObject markRead(String receiver, String sender) throws Exception {
        JSONObject p = new JSONObject();
        p.put("p_receiver", receiver);
        p.put("p_sender", sender);
        return rpc("mark_read", p);
    }
}
