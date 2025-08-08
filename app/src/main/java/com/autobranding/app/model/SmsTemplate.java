package com.autobranding.app.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

public class SmsTemplate implements Parcelable {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("content")
    private String content;

    @SerializedName("is_default")
    private boolean isDefault;

    public SmsTemplate() {}

    public SmsTemplate(String name, String content) {
        this.name = name;
        this.content = content;
        this.isDefault = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }

    // Parcelable implementation
    protected SmsTemplate(Parcel in) {
        id = in.readInt();
        name = in.readString();
        content = in.readString();
        isDefault = in.readByte() != 0;
    }

    public static final Creator<SmsTemplate> CREATOR = new Creator<SmsTemplate>() {
        @Override
        public SmsTemplate createFromParcel(Parcel in) {
            return new SmsTemplate(in);
        }

        @Override
        public SmsTemplate[] newArray(int size) {
            return new SmsTemplate[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(name);
        dest.writeString(content);
        dest.writeByte((byte) (isDefault ? 1 : 0));
    }

    @Override
    public int describeContents() {
        return 0;
    }
}
