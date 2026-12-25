/*
 * CustomEventHandler.java
 * Created by: Mahad Asghar on 12/08/2022.
 *
 *  Copyright © 2022 BjsSoftSolution. All rights reserved.
 */

package com.example.serial_communication;

import android.util.Log;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.content.BroadcastReceiver;
import io.flutter.plugin.common.EventChannel;
import java.util.Map;

class CustomEventHandler extends BroadcastReceiver implements EventChannel.StreamHandler {
    // One per plugin instance, never static: when Android opens a second copy of the app, closing that copy's engine
    // cancels its own handler. With a shared field that also cut off the running copy, which then never heard the
    // serial port again.
    private volatile EventChannel.EventSink events;
    static final Handler mainHandler = new Handler(Looper.getMainLooper());


    @Override
    public void onListen(Object arguments, EventChannel.EventSink events) {
        this.events = events;

    }

    @Override
    public void onCancel(Object arguments) {
        events = null;
    }

    void sendEvent(final Map<String,String> response) {
        // Runnable runnable = () -> events.success(response);
        // mainHandler.post(runnable);
        if (response != null && events != null && mainHandler != null) {
            mainHandler.post(new Runnable() {
              @Override
              public void run() {
                EventChannel.EventSink sink = events;
                if (sink == null) return; // cancelled in the meantime
                try {
                    sink.success(response);
                } catch (Exception e) {
                    Log.e("CustomEventHandler", "Exception sendEvent: " + e.toString());
                }    
              }
            });
        }  
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (events != null) {
            events.success("Hello");
        }
    }

}