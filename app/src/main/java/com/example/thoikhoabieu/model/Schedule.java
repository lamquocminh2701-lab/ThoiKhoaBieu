package com.example.thoikhoabieu.model;

import com.example.thoikhoabieu.util.DateUtil;

import org.json.JSONException;
import org.json.JSONObject;

/** Một buổi học (một dòng trong bảng "schedule" của SQLite). */
public class Schedule {
    /** Trạng thái môn học. */
    public static final String DANG_HOC = "DANG_HOC";
    public static final String HOAN_THANH = "HOAN_THANH";
    public static final String TAM_NGHI = "TAM_NGHI";
    public static final String[] STATUSES = {DANG_HOC, HOAN_THANH, TAM_NGHI};

    /** Loại lịch: lịch học, hoặc lịch cá nhân (đi chơi, ngoại khóa, ...). */
    public static final String TYPE_STUDY = "HOC";
    public static final String TYPE_PERSONAL = "CA_NHAN";

    /** Khóa chính (id) của bảng dưới dạng chuỗi; null khi chưa được lưu. */
    public String id;
    public String subject;
    public String className;
    public String room;
    /** yyyy-MM-dd */
    public String date;
    public int startMin;
    public int endMin;
    public String note;
    public String status = DANG_HOC;
    /** TYPE_STUDY (mặc định) hoặc TYPE_PERSONAL. */
    public String type = TYPE_STUDY;

    public Long trashedAt;
    public Long purgeAfter;
    public boolean isPriority;
    public boolean isPersonal() {
        return TYPE_PERSONAL.equals(type);
    }
    public static String typeLabel(String type) {
        return TYPE_PERSONAL.equals(type) ? "Lịch cá nhân" : "Lịch học";
    }
    /** Dòng địa điểm: lịch học hiện phòng, lịch cá nhân hiện “Cá nhân” kèm địa điểm (nếu có). */
    public String placeText() {
        String r = room == null ? "" : room.trim();
        if (!isPersonal()) return room;
        return r.isEmpty() ? "Cá nhân" : "Cá nhân · " + r;
    }
    public boolean isTrashed() {
        return trashedAt != null && trashedAt > 0;
    }
    public boolean isPurgeEligible() {
        return isTrashed() && System.currentTimeMillis() >= trashedAt + com.example.thoikhoabieu.data.ScheduleRepository.TRASH_MS;
    }
    //    lịch học được tạm lưu trong thùng rác 30 ngày trước khi xóa vĩnh viễn
    public String timeLeftText() {
        if (!isTrashed()) return "";
        long diff = (trashedAt + com.example.thoikhoabieu.data.ScheduleRepository.TRASH_MS) - System.currentTimeMillis();
        if (diff <= 0) return "Đã đủ điều kiện xóa vĩnh viễn";
        long days = diff / (24 * 3600 * 1000L);
        long hours = (diff % (24 * 3600 * 1000L)) / (3600 * 1000L);
        if (days > 0) {
            return "Còn " + days + " ngày " + hours + " giờ để khôi phục";
        } else {
            long mins = (diff % (3600 * 1000L)) / (60 * 1000L);
            return "Còn " + hours + " giờ " + mins + " phút để khôi phục";
        }
    }
    //  Thời gian buổi học
    public int duration() {
        return endMin - startMin;
    }
    //  Số tiết học
    public int periods() {
        return DateUtil.periods(startMin, endMin);
    }
    //  chuyển đổi thời gian thành thời gian buổi học
    public String timeRange() {
        return DateUtil.hm(startMin) + "–" + DateUtil.hm(endMin);
    }
    //    kiểm tra buổi học có ghi chú ko
    public boolean hasNote() {
        return note != null && !note.trim().isEmpty();
    }
    //  Trạng thái môn
    public static String statusLabel(String status) {
        if (HOAN_THANH.equals(status)) return "Đã hoàn thành";
        if (TAM_NGHI.equals(status)) return "Tạm nghỉ";
        return "Đang học";
    }
    //  chuyển một đối tượng Schedule thành JSONObject
    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("subject", subject);
        o.put("className", className);
        o.put("room", room);
        o.put("date", date);
        o.put("startMin", startMin);
        o.put("endMin", endMin);
        o.put("note", note == null ? "" : note);
        o.put("status", status == null ? DANG_HOC : status);
        o.put("type", type == null ? TYPE_STUDY : type);
        if (trashedAt != null) o.put("trashedAt", trashedAt);
        if (purgeAfter != null) o.put("purgeAfter", purgeAfter);
        o.put("isPriority", isPriority);
        return o;
    }
    //tạo Schedule uuwf JSON Object để khôi phục hoặc nhập dữ liệu.
    public static Schedule fromJson(JSONObject o) {
        Schedule s = new Schedule();
        s.id = o.optString("id", null);
        s.subject = o.optString("subject", "");
        s.className = o.optString("className", "");
        s.room = o.optString("room", "");
        s.date = o.optString("date", "");
        s.startMin = o.optInt("startMin");
        s.endMin = o.optInt("endMin");
        s.note = o.optString("note", "");
        s.status = o.optString("status", DANG_HOC);
        s.type = o.optString("type", TYPE_STUDY);
        if (o.has("trashedAt")) s.trashedAt = o.optLong("trashedAt");
        if (o.has("purgeAfter")) s.purgeAfter = o.optLong("purgeAfter");
        s.isPriority = o.optBoolean("isPriority", false);
        return s;
    }
}