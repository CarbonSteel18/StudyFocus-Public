~ $ unzip -p "$ZIP" 'bugreport-*.txt' |
strings -n 8 |
grep -in -A 100 -B 15 -E 'tid=21767|sysTid=21767|"main"|MainActivity' |
tail -n 180 > ~/studyfocus-main-thread.txt

wc -l ~/studyfocus-main-thread.txt
cat ~/studyfocus-main-thread.txt
180 /data/data/com.termux/files/home/studyfocus-main-thread.txt
1827942-01-01 11:48:06.318 10149 14258 14340 I Finsky  : [361] AU2: current managed auto update config: AUTO_UPDATE_POLICY_UNSPECIFIED
1827943-01-01 11:48:06.359 10149 14258 14340 I Finsky  : [361] [Dumpsys] Auto Update (Time to dump: 56ms)
1827944-01-01 11:48:06.390 10149 14258 14340 I Finsky  : [361] [Dumpsys] InstallQueue (Time to dump: 27ms)
1827945-01-01 11:48:06.396 10149 14258 14340 I Finsky  : [361] [Dumpsys] PhoneskyJobs (Time to dump: 1ms)
1827946-01-01 11:48:06.398 10149 14258 14340 I Finsky  : [361] [Dumpsys] SystemJobs (Time to dump: 1ms)
1827947-01-01 11:48:06.425 10149 14258 14340 I Finsky  : [361] [Dumpsys] PlayOnboarding (Time to dump: 25ms)
1827948-01-01 11:48:06.442 10149 14258 14340 I Finsky  : [361] [Dumpsys] Restores (Time to dump: 14ms)
1827949-01-01 11:48:06.448 10149 14258 14340 I Finsky  : [361] [Dumpsys] PackagesNotRestored (Time to dump: 5ms)
1827950-01-01 11:48:06.453 10149 14258 14340 I Finsky  : [361] [Dumpsys] Holdoff (Time to dump: 3ms)
1827951-01-01 11:48:06.454 10149 14258 14340 I Finsky  : [361] [Dumpsys] PAI/restore acquisition (Time to dump: 0ms)
--
1828078-01-01 11:48:09.101 10151  4400 22298 I abpi    : (REDACTED) filterInvalidEvents pre-filter size=%s
1828079-01-01 11:48:09.102 10151  4400 22298 I abpi    : (REDACTED) post-filter events size=%s
1828080-01-01 11:48:09.117 10151  4400  4496 I giqg    : Injected full hotword model bytes into HotwordInfo.
1828081-01-01 11:48:09.119 10151  4400 22299 I abpi    : (REDACTED) filterInvalidEvents pre-filter size=%s
1828082-01-01 11:48:09.119 10151  4400 22299 I abpi    : (REDACTED) post-filter events size=%s
1828083-01-01 11:48:09.126 10151  4400 22297 I abpi    : (REDACTED) filterInvalidEvents pre-filter size=%s
1828084-01-01 11:48:09.126 10151  4400 22297 I abpi    : (REDACTED) post-filter events size=%s
1828085-01-01 11:48:08.647  root 13931 13931 I         : [name:spm&][SPM] mcusys was not off
1828086-01-01 11:48:08.647  root 13931 13931 I         : [name:spm&] Pending Wakeup Sources: disp_crtc0_wakelock
1828087-01-01 11:48:08.915  1000  1009  1009 I instant_current: cic_idx:0
1828088-01-01 11:48:08.919  1000  1009  1009 I instant_current: cic_idx:0
1828089-01-01 11:48:08.943  1000  1009  1009 W healthd : battery l=71 v=4075 t=31.0 h=2 st=3 c=-425700 fc=5067000 cc=268 chg=
1828090-01-01 11:48:08.963  1000  1009  1009 W HealthLoop: debug.nt.screen_brightness:6.282065
1828091-01-01 11:48:09.072  1000  1719  1719 I         : hang_detect HANG_KICK ( 300)
1828092-01-01 11:48:09.072  1000  1719  1719 I         : [Hang_Detect] hang_detect enabled 10
1828093:01-01 11:48:09.912  1000  1656  1715 W ActivityTaskManager: Activity destroy timeout for ActivityRecord{264873369 u0 com.study.focus/.MainActivity t343 f}}
1828094-01-01 11:48:09.915  1000  1656  1715 I ImeTracker: system_server:8264d3eb: onRequestHide at ORIGIN_SERVER reason IME_REQUESTED_CHANGED_LISTENER fromUser false
1828095-01-01 11:48:09.920  1000  1656  1850 I ImeTracker: system_server:8264d3eb: onCancelled at PHASE_SERVER_SHOULD_HIDE
1828096-01-01 11:48:09.921  1000  1008  1008 I hwcomposer: [HWCDisplay] [Display_0 (type:1, mode:2)] fps:0.256383,dur:7800.83,max:7796.27,min:4.56
1828097-01-01 11:48:09.938  1000  1059  1139 I SurfaceFlinger: onHandleDestroyed: layerId=35001, name=Surface(name=591c209 InputMethod)/@0xff5f43c - animation-leash of insets_animation#35001
1828098:01-01 11:48:09.938  1000  1059  2924 I SurfaceFlinger: onHandleDestroyed: layerId=34994, name=5ca7819 com.study.focus/com.study.focus.MainActivity#34994
1828099:01-01 11:48:09.938  1000  1059  2924 I SurfaceFlinger: onHandleDestroyed: layerId=34986, name=ActivityRecord{264873369 u0 com.study.focus/.MainActivity t343}#34986
1828100-01-01 11:48:09.938  1000  1059  1139 I SurfaceFlinger: onHandleDestroyed: layerId=35016, name=Task=343#35016
1828101-01-01 11:48:09.914  root   246   246 I [DISP]mtk_dsi_esd_cmp: expect[0x1], read[0x1]
1828102-01-01 11:48:10.754  1000  1656  1800 I NtCharge: mLastBatteryCycleCount:268
1828103-01-01 11:48:10.758  1000  1656  1800 I NtCharge: NTStabilityGetBattHealthInfo:100mRealBatSoh:95
1828104-01-01 11:48:09.952  1000  1039  1039 I battery_health_proc_show: bat_health = 95!
1828105-01-01 11:48:09.967  1000  1039  1039 I battery_health_proc_show: bat_health = 95!
1828106-01-01 11:48:10.773  1000  1656  1800 I NtCharge: NTStabilityGetBattHealthInfo:100mRealBatSoh:95
1828107-01-01 11:48:10.827  1000  1017  1063 I SCP-HfLooper: [SCP_HAL] step_counter: 5548
1828108-01-01 11:48:10.831  1000  1656  1804 W AppOps  : Noting op not finished: uid 10146 pkg com.google.android.gms code 79 startTime of in progress event=1798784279491
1828109-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter: Write failure
1828110-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter: java.io.IOException: write failed: EPIPE (Broken pipe)
1828111-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at libcore.io.IoBridge.write(IoBridge.java:644)
1828112-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at java.io.FileOutputStream.write(FileOutputStream.java:436)
1828113-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at com.android.internal.util.FastPrintWriter.flushBytesLocked(FastPrintWriter.java:355)
1828114-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at com.android.internal.util.FastPrintWriter.flushLocked(FastPrintWriter.java:378)
1828115-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at com.android.internal.util.FastPrintWriter.appendLocked(FastPrintWriter.java:323)
1828116-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at com.android.internal.util.FastPrintWriter.appendLocked(FastPrintWriter.java:316)
1828117-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at com.android.internal.util.FastPrintWriter.print(FastPrintWriter.java:500)
1828118-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at java.io.PrintWriter.println(PrintWriter.java:822)
1828119-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at ftyw.apply(PG:137)
1828120-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at hasf.apply(PG:17)
1828121-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at hlpd.c(PG:3)
1828122-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at hlpe.run(PG:36)
1828123-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at engr.run(PG:5)
1828124-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at hkkv.run(PG:46)
1828125-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at engd.run(PG:81)
1828126-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at java.lang.Thread.run(Thread.java:1571)
1828127-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at enhw.run(PG:63)
1828128-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter: Caused by: android.system.ErrnoException: write failed: EPIPE (Broken pipe)
1828129-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at libcore.io.Linux.writeBytes(Native Method)
1828130-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at libcore.io.Linux.write(Linux.java:366)
1828131-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at libcore.io.ForwardingOs.write(ForwardingOs.java:679)
1828132-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at libcore.io.BlockGuardOs.write(BlockGuardOs.java:465)
1828133-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at libcore.io.ForwardingOs.write(ForwardingOs.java:679)
1828134-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         at libcore.io.IoBridge.write(IoBridge.java:639)
1828135-01-01 11:48:10.941 10151  4400  4496 W FastPrintWriter:         ... 16 more
1828136-01-01 11:48:10.973 10151 20951 21143 I ftkt    : #audio# getAudioState
1828137-01-01 11:48:10.974 10151 20951 21143 I ftkm    : #audio# NOT dumping audio state due to no data...
1828138-01-01 11:48:10.982 10151 20951 20999 I chbox:googleapp: Waiting for a blocking GC ProfileSaver
1828139-01-01 11:48:11.008 10151 20951 20999 I chbox:googleapp: WaitForGcToComplete blocked ProfileSaver on Background for 25.947ms
1828140-01-01 11:48:11.225  1000  1059  1059 I BufferQueueProducer: [Taskbar#156](this:0xb400007d52d94828,id:-1,api:0,p:-1,c:1059) queueBuffer: fps=0.02 dur=59997.81 max=59997.81 min=59997.81
1828141-01-01 11:48:11.227  1000  1008  1008 I hwcomposer: [HWCDisplay] [Display_0 (type:1, mode:2)] fps:2.296998,dur:1306.05,max:1259.59,min:17.48
1828142-01-01 11:48:11.379 10151  3319  3937 I gimb    : HDM. Trusted hotword enabled for flag
1828143-01-01 11:48:11.380 10151  3319  3938 I ftkt    : #audio# getAudioState
1828144-01-01 11:48:11.380 10151  3319  3938 I ftkm    : #audio# dumping audio state...
1828145-01-01 11:48:11.771  1000  1145  1145 I touch_boost: enable=0, boost_up=1, boost_down=1, render_deboost=0, active_time=1, duration=1500, idleprefer(TA,FG)=(0,0), util(TA,FG)=(0,0), freq(c0,c1,c2)=(1800000,900000,0)
1828146-01-01 11:48:11.772  1000  1145  1145 I touch_boost: set_top_grp_aware
1828147-01-01 11:48:11.772  1000  1145  1145 I mtkpower_client: perf_lock_acq, hdl:82992, dur:2000, num:4, pid:1145, tid:1145
1828148-01-01 11:48:11.773  1000  1145  1145 I mtkpower_client: ret_hdl:83011
1828149-01-01 11:48:11.773  1000  1145  1145 I touch_boost: enable=1, boost_up=1, boost_down=1, render_deboost=0, active_time=1, duration=1500, idleprefer(TA,FG)=(0,0), util(TA,FG)=(0,0), freq(c0,c1,c2)=(450000,900000,0)
1828150-01-01 11:48:11.773  1000  1145  1145 I mtkpower_client: perf_lock_acq, hdl:0, dur:1500, num:14, pid:1145, tid:1145
1828151-01-01 11:48:11.773  root  1034  1125 I libPowerHal: [perfLockAcq] idx:1 hdl:83011 hint:-1 pid:1145 tid:1145 duration:2000 lock_user:touch_boost => ret_hdl:83011
1828152-01-01 11:48:11.773  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:3409100, param:1
1828153-01-01 11:48:11.773  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:3409200, param:5
1828154-01-01 11:48:11.774  1000  1145  1145 I mtkpower_client: ret_hdl:83012
1828155-01-01 11:48:11.774  1000  1145  1145 I touch_boost: set_top_grp_aware
1828156-01-01 11:48:11.774  1000  1145  1145 I mtkpower_client: perf_lock_acq, hdl:83011, dur:2000, num:4, pid:1145, tid:1145
1828157-01-01 11:48:11.774  root  1034  1125 I libPowerHal: [perfLockAcq] idx:3 hdl:83012 hint:-1 pid:1145 tid:1145 duration:1500 lock_user:touch_boost => ret_hdl:83012
1828158-01-01 11:48:11.774  root  1034  1125 I libPowerHal: [setClusterFreq] touch_boost set cpufreq[0] min:450000 max:-1 cpufreq[1] min:900000 max:-1
1828159-01-01 11:48:11.774  root  1034  1125 I libPowerHal: [setClusterFreq]  set cpu_ctrl cpufreq: -1 -1 900000 -1
1828160-01-01 11:48:11.774  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1404100, param:0
1828161-01-01 11:48:11.774  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1404300, param:0
1828162-01-01 11:48:11.774  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1408100, param:0
1828163-01-01 11:48:11.774  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1408300, param:0
1828164-01-01 11:48:11.775  1000  1145  1145 I mtkpower_client: ret_hdl:83011
1828165-01-01 11:48:11.775  root  1034  1125 I libPowerHal: [perfLockAcq] idx:1 hdl:83011 hint:-1 pid:1145 tid:1145 duration:2000 lock_user:touch_boost => ret_hdl:83011
1828166-01-01 11:48:11.775  root  1034  1125 I libPowerHal: [PU] scn:1, update
1828167-01-01 11:48:11.777  1000  1059  1450 E SurfaceFlinger: MtkDuration override mode is disabled
1828168-01-01 11:48:11.778  1000  1059  1450 I PowerHalWrapper: updateFps(): 120
1828169-01-01 11:48:11.795  1000  1008  1008 I hwcomposer: [HWCDisplay] (0) setActiveConfigWithConstraints config:0
1828170-01-01 11:48:11.795  1000  1008  1008 I hwcomposer: [HWCDisplay] setActiveConfigWithConstraints(), now 86979200834106, diff 152384, estimated_applied_time 16666667 queued_size:0
1828171-01-01 11:48:10.995  1000  1415  1415 I         : [DISP]mtk_drm_crtc_mode_check++ from 2 to 0
1828172-01-01 11:48:10.995  1000  1415  1415 I         : [DISP]mtk_crtc_disp_mode_switch_begin++ from 2 to 0
1828173-01-01 11:48:10.995  1000  1415  1415 I         : [DISP]mtk_crtc_disp_mode_switch_begin++ from 60 to 120
1828174-01-01 11:48:10.995  1000  1415  1415 I [DISP][fps]: drm_invoke_fps_chg_callbacks,new_fps =120
1828175-01-01 11:48:10.995  root   254   254 I         : [DISP]mtk_drm_mode_switch_thread++
1828176-01-01 11:48:11.803  1000  1008  3089 I hwcomposer: [HWCDisplay] updateAppliedConfigState: applied config complete[idx:7041, config:0]
1828177-01-01 11:48:10.996  root   254   254 I         : [DISP]mtk_drm_mode_switch_thread--
1828178-01-01 11:48:10.996  1000  1415  1415 I         : [DISP]mtk_crtc_disp_mode_switch_begin--
1828179-01-01 11:48:11.812  1000  1059  1059 I PowerHalWrapper: updateFps(): 120
1828180-01-01 11:48:11.812  1000  1059  1059 I PowerHalWrapper: mEnableMultiDisplayMode enable=0 fps=120
1828181-01-01 11:48:11.812  1000  1059  1059 I mtkpower_client: PowerHal_Wrap_EnableMultiDisplayMode, enable:0 fps:120 CurMultiDisplayMode:-1
1828182-01-01 11:48:11.812  1000  1059  1059 I BufferQueueProducer: [Application Error: com.study.focus#35007](this:0xb400007d52defa28,id:-1,api:0,p:-1,c:1059) queueBuffer: fps=1.34 dur=12705.00 max=12571.55 min=7.79
1828183-01-01 11:48:11.813  1000  1059  1059 I PowerHalWrapper: updateFps(): 120
1828184-01-01 11:48:11.835  1000  1145  1145 I touch_boost: enable=0, boost_up=1, boost_down=1, render_deboost=0, active_time=1, duration=1500, idleprefer(TA,FG)=(0,0), util(TA,FG)=(0,0), freq(c0,c1,c2)=(450000,900000,0)
1828185-01-01 11:48:11.835  1000  1145  1145 I mtkpower_client: perf_lock_rel, hdl:83012, tid:1145
1828186-01-01 11:48:11.835  1000  1145  1145 I touch_boost: set_top_grp_aware
1828187-01-01 11:48:11.835  1000  1145  1145 I mtkpower_client: perf_lock_acq, hdl:83011, dur:2000, num:4, pid:1145, tid:1145
1828188-01-01 11:48:11.835  root  1034  1125 I libPowerHal: [perfLockRel] hdl:83012, idx:3
1828189-01-01 11:48:11.836  root  1034  1125 I libPowerHal: [setClusterFreq]  set cpu_ctrl cpufreq: -1 -1 -1 -1
1828190-01-01 11:48:11.836  root  1034  1125 I libPowerHal: [PD] touch_boost update cmd:1404100 param:0
1828191-01-01 11:48:11.836  root  1034  1125 I libPowerHal: [PD] touch_boost update cmd:1404300 param:0
1828192-01-01 11:48:11.836  root  1034  1125 I libPowerHal: [PD] touch_boost update cmd:1408100 param:0
1828193-01-01 11:48:11.836  root  1034  1125 I libPowerHal: [PD] touch_boost update cmd:1408300 param:0
1828194-01-01 11:48:11.836  1000  1656  1713 W WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda2@1c3d8e4
1828195-01-01 11:48:11.836  1000  1656  3746 I START_DEBUG: remove START_TIMEOUT removeProcess    ProcessRecord :ProcessRecord{b860255 21767:com.study.focus/u0a344}
1828196-01-01 11:48:11.836  1000  1656  3746 I ActivityManager: Killing 21767:com.study.focus/u0a344 (adj 900): crash
1828197-01-01 11:48:11.837  1000  1656  3746 I START_DEBUG: remove ALL_TIMEOUT cleanup   ProcessRecord :ProcessRecord{b860255 21767:com.study.focus/u0a344}
1828198-01-01 11:48:11.837  1000  1145  1145 I mtkpower_client: ret_hdl:83011
1828199-01-01 11:48:11.837  1000  1145  1145 I touch_boost: enable=1, boost_up=1, boost_down=1, render_deboost=0, active_time=1, duration=1500, idleprefer(TA,FG)=(0,0), util(TA,FG)=(0,0), freq(c0,c1,c2)=(450000,900000,0)
--
1828256-01-01 11:48:11.908  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#33027 parentId=155} producedId=684 frameNumber=655 -> producedId=684 frameNumber=71
1828257-01-01 11:48:11.916  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#33027 parentId=155} producedId=684 frameNumber=655 -> producedId=684 frameNumber=72
1828258-01-01 11:48:11.924  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#33027 parentId=155} producedId=684 frameNumber=655 -> producedId=684 frameNumber=73
1828259-01-01 11:48:11.933  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#33027 parentId=155} producedId=684 frameNumber=655 -> producedId=684 frameNumber=74
1828260-01-01 11:48:11.941  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#33027 parentId=155} producedId=684 frameNumber=655 -> producedId=684 frameNumber=75
1828261-01-01 11:48:11.950  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#33027 parentId=155} producedId=684 frameNumber=655 -> producedId=684 frameNumber=76
1828262-01-01 11:48:11.958  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#33027 parentId=155} producedId=684 frameNumber=655 -> producedId=684 frameNumber=77
1828263-01-01 11:48:11.966  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#33027 parentId=155} producedId=684 frameNumber=655 -> producedId=684 frameNumber=78
1828264-01-01 11:48:11.967  1000  1059  1059 I SurfaceFlinger: onHandleDestroyed: layerId=35009, name=Dim Layer for - Display 0 name="Built-in Screen"#35009
1828265-01-01 11:48:11.975  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#33027 parentId=155} producedId=684 frameNumber=655 -> producedId=684 frameNumber=79
1828266-01-01 11:48:11.206  root 32317 32317 I binder  : undelivered TRANSACTION_COMPLETE
1828267-01-01 11:48:11.206  root 32317 32317 I binder  : undelivered transaction 90541062, process died.
1828268-01-01 11:48:11.207  root 32317 32317 I binder  : undelivered transaction 90541184, process died.
1828269-01-01 11:48:12.011  1000  1656  1715 W ActivityManager: setHasOverlayUi called on unknown pid: 21767
1828270-01-01 11:48:12.016  1000  1656  3528 W WindowManager: Cannot find window which accessibility connection is added to
1828271:01-01 11:48:12.016  1000  1059  2875 I SurfaceFlinger: onHandleDestroyed: layerId=34995, name=com.study.focus/com.study.focus.MainActivity#34995
1828272-01-01 11:48:12.017  1000  1059  1406 I SurfaceFlinger: onHandleDestroyed: layerId=34999, name=Surface(name=c8259ff Taskbar)/@0xb702afd - animation-leash of insets_animation#34999
1828273-01-01 11:48:12.017  1000  1059  2875 I SurfaceFlinger: onHandleDestroyed: layerId=34998, name=Surface(name=1ebca9c StatusBar)/@0x1ba23c8 - animation-leash of insets_animation#34998
1828274-01-01 11:48:12.018  1000  1059  1059 I SurfaceFlinger: onHandleDestroyed: layerId=35003, name=WindowToken{14a4c4c type=2003 android.view.ViewRootImpl$W@dbd847f}#35003
1828275-01-01 11:48:12.018  1000  1059  1059 I SurfaceFlinger: onHandleDestroyed: layerId=35007, name=Application Error: com.study.focus#35007
1828276-01-01 11:48:12.018  1000  1059  1059 I SurfaceFlinger: onHandleDestroyed: layerId=35017, name=Surface(name=ea9d495 Application Error: com.study.focus)/@0x239e0ac - animation-leash of window_animation#35017
1828277-01-01 11:48:12.018  1000  1059  1059 I SurfaceFlinger: onHandleDestroyed: layerId=35004, name=ea9d495 Application Error: com.study.focus#35004
1828278-01-01 11:48:11.213  root 32317 32317 I binder  : undelivered transaction 90541182, process died.
1828279-01-01 11:48:12.019  1000  1656  1732 I libprocessgroup: Removed cgroup /sys/fs/cgroup/apps/uid_10344/pid_21767
1828280-01-01 11:48:12.020  root   982   982 I Zygote  : Process 21767 exited due to signal 9 (Killed)
1828281-01-01 11:48:12.026  1000  1059  1059 E BpTransactionCompletedListener: Failed to transact (-32)
1828282-01-01 11:48:12.101 10147  8346  8388 I eejv    : reclaimMemory: Clearing caches
1828283-01-01 11:48:12.102 10147  8346  8388 I ekjn    : HadesBitmapStore: Purged 0 images during memory reclamation
1828284-01-01 11:48:12.102 10147  8346  8388 W ehhe    : TextClassifierLibManagerImpl: Reclaiming memory at level: 40
1828285-01-01 11:48:12.110 shell 22507 22507 W dumpsys : Thread Pool max thread count is 0. Cannot cache binder as linkToDeath cannot be implemented. serviceName: dropbox
1828286-01-01 11:48:12.132 shell 22509 22509 W dumpsys : Thread Pool max thread count is 0. Cannot cache binder as linkToDeath cannot be implemented. serviceName: dropbox
1828287-01-01 11:48:12.147 shell 22511 22511 W dumpsys : Thread Pool max thread count is 0. Cannot cache binder as linkToDeath cannot be implemented. serviceName: stats
1828288-01-01 11:48:12.327 10146  2455  4395 I ActivityScheduler: nextTriggerTime: 163901095, in 54484ms, detectorType: 39, FULL_TYPE alarmWindowMillis: 7500
1828289-01-01 11:48:11.539  logd   513   513 I logd    : logdr: UID=2000 GID=2000 PID=22513 n tail=0 logMask=99 pid=0 start=1798784196000000000ns deadline=0ns
1828290-01-01 11:48:11.595  root 14686 14686 I chg_check_pmic_info: psp:65 - 0
1828291-01-01 11:48:11.602  root 14686 14686 E check_pps_status: typec_attach=0, pd_type=0
1828292-01-01 11:48:11.602  root 14686 14686 I check_abnormal_status: [nt_abnormal_status] : 0
1828293-01-01 11:48:11.602  root 14686 14686 E cooling_state_to_charger_limit: lst_rnd_alg_idx :-1
1828294-01-01 11:48:11.603  root 14686 14686 I instant_current: cic_idx:0
1828295-01-01 11:48:11.611  root 14686 14686 I chg_check_pmic_info: psp:64 - 4
1828296-01-01 11:48:11.611  root 14686 14686 E         : chg_check_status Couldn't get psy
1828297-01-01 11:48:11.613  root 14686 14686 I instant_current: cic_idx:0                                       1828298-01-01 11:48:11.618  root 14686 14686 I chg_check_pmic_info: psp:0 - 3
1828299-01-01 11:48:11.618  root 14686 14686 I Pump    : 0x1,pump_en:0,ovp:0,wpc:0, fcc:-700,fv:4490,icl:2000,ibus_ma:0,usb_sus:0,wls_sus:0,BattInit:1, chg_type:4,soc:71,soc_time:0,soc_pre:71,real_cap:3597570,htemp_charge:0,plug_in:0,plugGpio:0,usbTemp:29,battTemp:31,CHG_EN:1,CHG_STATUS:3,AICL:-1,AICR:100,CV:4490,MIVR:4400,ICHG:2000,BOOST_CV:4650,BOOST_EN:0,BOOST_CC:2400,aging_mode:0,NT_CHG_TYPE:Unknown,CAM_LMT:{[ON_OFF]9000,[HV_CHG]1,[LMT_C]-1,hvcharger:0}                                           1828300-01-01 11:48:11.618  root 14686 14686 I [NT]lst_rnd_alg_idx: -1                                          1828301------- 0.120s was the duration of 'SYSTEM LOG' ------