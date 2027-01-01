~ $ wc -l ~/studyfocus-crash-extract.txt
head -n 120 ~/studyfocus-crash-extract.txt
250 /data/data/com.termux/files/home/studyfocus-crash-extract.txt
1958849-01-01 11:48:03.235  root 22111 22111 I apexd   : Started. subcommand = (null)
1958850-01-01 11:48:03.236  root 22111 22111 W apexd   : Thread Pool max thread count is 0. Cannot cache binder as linkToDeath cannot be implemented. serviceName: vold
1958851-01-01 11:48:03.236  root 22111 22111 I apexd   : Scanning /odm/apex for pre-installed ApexFiles
1958852-01-01 11:48:03.236  root 22111 22111 W apexd   : /odm/apex does not exist. Skipping
1958853-01-01 11:48:03.236  root 22111 22111 I apexd   : Scanning /vendor/apex for pre-installed ApexFiles
1958854-01-01 11:48:03.236  root 22111 22111 I apexd   : Found pre-installed APEX /vendor/apex/com.google.android.widevine.nonupdatable.apex
1958855-01-01 11:48:03.236  root 22111 22111 I apexd   : Scanning /product/apex for pre-installed ApexFiles
1958856-01-01 11:48:03.236  root 22111 22111 W apexd   : /product/apex does not exist. Skipping
1958857-01-01 11:48:03.236  root 22111 22111 I apexd   : Scanning /system_ext/apex for pre-installed ApexFiles
1958858-01-01 11:48:03.236  root 22111 22111 I apexd   : Found pre-installed APEX /system_ext/apex/com.android.compos.apex
1958859-01-01 11:48:03.236  root 22111 22111 I apexd   : Found pre-installed APEX /system_ext/apex/com.android.vndk.v31.apex
1958860-01-01 11:48:03.236  root 22111 22111 I apexd   : Found pre-installed APEX /system_ext/apex/com.android.vndk.v33.apex
--
1958886-01-01 11:48:03.237  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.neuralnetworks_compressed.apex
1958887-01-01 11:48:03.237  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.ondevicepersonalization_compressed.apex
1958888-01-01 11:48:03.237  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.os.statsd_compressed.apex
1958889-01-01 11:48:03.237  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.permission_compressed.apex
1958890-01-01 11:48:03.237  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.resolv_compressed.apex
1958891-01-01 11:48:03.237  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.rkpd_compressed.apex
1958892-01-01 11:48:03.237  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.scheduling_compressed.apex
1958893-01-01 11:48:03.237  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.sdkext_compressed.apex
1958894-01-01 11:48:03.238  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.tethering_compressed.apex
1958895-01-01 11:48:03.238  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.tzdata6.apex
1958896-01-01 11:48:03.238  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.uwb_compressed.apex
1958897-01-01 11:48:03.238  root 22111 22111 I apexd   : Found pre-installed APEX /system/apex/com.google.android.wifi_compressed.apex
1958898:01-01 11:48:04.044  1000  1656  1842 I NtAnrHelper: startPreDump: pid= 21767, packageName= com.study.focus
1958899-01-01 11:48:04.044  1000  1656  1842 I NtAnrHelper: dump too close
1958900-01-01 11:48:04.045  1000  1656 22117 I ActivityManager: Collecting stacks for pid 21767 into temporary file temp_anr_3241060229764234679.txt
1958901-01-01 11:48:04.042  1000  1656  1656 W AnrMainProcessD: type=1400 audit(0.0:210024211): avc:  denied  { read } for  name="transactions" dev="binder" ino=1048588 scontext=u:r:system_server:s0 tcontext=u:object_r:binderfs_logs_transactions:s0 tclass=file permissive=0
1958902-01-01 11:48:04.046  1000  1656 22117 E android.os.Debug: Failed to get binder state info for pid: 21767 status: -2: No such file or directory
1958903-01-01 11:48:03.243  root 22111 22111 I apexd   : Populating APEX database from mounts...
1958904:01-01 11:48:04.049  1000  1656 22118 I NtAnrHelper[DumpLooperTask](com.study.focus): execute cost 4 ms
1958905-01-01 11:48:04.050  1000  1656 22117 I system_server: libdebuggerd_client: started dumping process 21767
1958906-01-01 11:48:03.243  root 22111 22111 I apexd   : Found "/apex/com.android.vndk.v33@1" backed by file /system_ext/apex/com.android.vndk.v33.apex
1958907-01-01 11:48:03.243  root 22111 22111 I apexd   : Found "/apex/com.android.profiling@360499999" backed by file /system/apex/com.android.profiling.apex
1958908-01-01 11:48:03.243  root 22111 22111 I apexd   : Found "/apex/com.android.crashrecovery@360499999" backed by file /system/apex/com.android.crashrecovery.apex
1958909-01-01 11:48:03.243  root 22111 22111 I apexd   : Found "/apex/com.android.bt@360499999" backed by file /system/apex/com.android.bt.apex
1958910-01-01 11:48:03.244  root 22111 22111 I apexd   : Found "/apex/com.android.media@373513040" backed by file /data/apex/active/com.android.media@373513040.apex
1958911-01-01 11:48:03.244  root 22111 22111 I apexd   : Found "/apex/com.android.extservices@373040043" backed by file /data/apex/active/com.android.extservices@373040043.apex
1958912-01-01 11:48:03.244  root 22111 22111 I apexd   : Found "/apex/com.google.android.widevine@341310000" backed by file /vendor/apex/com.google.android.widevine.nonupdatable.apex
1958913-01-01 11:48:03.244  root 22111 22111 I apexd   : Found "/apex/com.android.compos@3" backed by file /system_ext/apex/com.android.compos.apex
1958914-01-01 11:48:03.244  root 22111 22111 I apexd   : Found "/apex/com.android.art@373041800" backed by file /data/apex/active/com.android.art@373041800.apex
1958915-01-01 11:48:03.244  root 22111 22111 I apexd   : Found "/apex/com.android.permission@373510400" backed by file /data/apex/active/com.android.permission@373510400.apex
1958916-01-01 11:48:03.244  root 22111 22111 I apexd   : Found "/apex/com.android.rkpd@373040040" backed by file /data/apex/active/com.android.rkpd@373040040.apex
--
1958954-01-01 11:48:03.249  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.wifi@373042040.apex
1958955-01-01 11:48:03.249  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.rkpd@373040040.apex
1958956-01-01 11:48:03.249  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.conscrypt@373041480.apex
1958957-01-01 11:48:03.249  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.mediaprovider@373512220.apex
1958958-01-01 11:48:03.250  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.cellbroadcast@373510180.apex
1958959-01-01 11:48:03.250  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.tethering@373511120.apex
1958960-01-01 11:48:03.250  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.ondevicepersonalization@373040040.apex
1958961-01-01 11:48:03.250  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.healthfitness@373041460.apex
1958962-01-01 11:48:03.250  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.resolv@373511100.apex
1958963-01-01 11:48:03.250  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.appsearch@373510340.apex
1958964-01-01 11:48:03.250  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.media.swcodec@373513000.apex
1958965-01-01 11:48:03.251  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.permission@373510400.apex
1958966:01-01 11:48:04.056  1000  1656 22119 I ActivityManager: Crashing app skipping ANR: com.android.server.am.ProcessErrorStateRecord@d8e7db9 Input dispatching timed out (5ca7819 com.study.focus/com.study.focus.MainActivity is not responding. Waited 5000ms for FocusEvent(hasFocus=false)).
1958967-01-01 11:48:03.252  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.scheduling@373040040.apex
1958968-01-01 11:48:03.252  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.extservices@373040043.apex
1958969-01-01 11:48:03.252  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.configinfrastructure@373041040.apex
1958970-01-01 11:48:03.252  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.uwb@373041200.apex
1958971-01-01 11:48:03.252  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.art@373041800.apex
1958972-01-01 11:48:03.252  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.sdkext@373040040.apex
1958973-01-01 11:48:03.252  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.ipsec@373040040.apex
1958974-01-01 11:48:03.253  root 22111 22111 I apexd   : Found updated apex /data/apex/active/com.android.neuralnetworks@373040040.apex
1958975-01-01 11:48:03.253  root 22111 22111 I AidlLazyServiceRegistrar: Registering service apexservice
1958976-01-01 11:48:03.253  1000   502   502 I servicemanager: Notifying apexservice they do (previously: don't) have clients when service is guaranteed to be in use
1958977-01-01 11:48:03.254  root 22111 22111 I AidlLazyServiceRegistrar: Trying to shut down the service. No clients in use for any service in process.
1958978-01-01 11:48:03.254  1000   502   502 I BpBinder: onLastStrongRef automatically unlinking death recipients:
--
1958982-01-01 11:48:03.254  root 22126 22126 I AidlLazyServiceRegistrar: Process has 1 (of 1 available) client(s) in use after notification apexservice has clients: 1
1958983-01-01 11:48:04.089  1000  1656 22124 W ProcessCpuTracker: Failed to stat(/proc/22037): android.system.ErrnoException: stat failed: ENOENT (No such file or directory)
1958984-01-01 11:48:04.089  1000  1656 22124 W ProcessCpuTracker: Skipping unknown process pid 22037
1958985-01-01 11:48:04.125  1000  1656  1681 I system_server: Background young concurrent mark compact GC freed 79MB AllocSpace bytes, 305(12MB) LOS objects, 52% free, 81MB/172MB, paused 451us,6.926ms total 74.611ms
1958986-01-01 11:48:04.208  1000  1656 22681 I HidlSensorManager: hidl_ssvc_poll: spurious wake up, back to work
1958987-01-01 11:48:03.403  root 32317 32317 I         : timesync boot 163838491344544 sched 86970808519611 android 01-01 06:18:04.207019
1958988-01-01 11:48:03.403  root 19896 19896 I         : [name:spm&][SPM] mcusys was not off
1958989-01-01 11:48:03.403  root 19896 19896 I         : [name:spm&] Pending Wakeup Sources: disp_crtc0_wakelock
1958990-01-01 11:48:04.337  1058   814   814 I tombstoned: received crash request for pid 21767
1958991-01-01 11:48:04.337  1058   814   814 I tombstoned: found intercept fd 512 for pid 21767 and type kDebuggerdJavaBacktrace
1958992-01-01 11:48:04.338  1000  1656 22117 I system_server: libdebuggerd_client: done dumping process 21767
1958993-01-01 11:48:04.338  1058   814   814 W tombstoned: skipping tombstone file creation due to intercept
1958994:01-01 11:48:04.338 10344 21767 21768 I com.study.focus: Wrote stack traces to tombstoned
1958995:01-01 11:48:04.338 10344 21767 21768 I com.study.focus: Thread[2,tid=21768,WaitingInMainSignalCatcherLoop,Thread*=0xb400006da6154be0,peer=0x2900020,"Signal Catcher"]: reacting to signal 3
1958996:01-01 11:48:04.338 10344 21767 21768 I com.study.focus:
1958997-01-01 11:48:04.479  1058   814   814 I tombstoned: received crash request for pid 1656
1958998-01-01 11:48:04.484  1000  1656  1678 I system_server: Wrote stack traces to tombstoned
1958999-01-01 11:48:04.484  1058   814   814 E tombstoned: Traces for pid 1656 written to: trace_29_1656_2027-01-01-11-48-04
1959000-01-01 11:48:03.781  root   246   246 I [DISP]mtk_dsi_esd_cmp: expect[0x9c], read[0x9c]
1959001-01-01 11:48:04.626  1058   814   814 I tombstoned: received crash request for pid 21767
1959002-01-01 11:48:04.628  1058   814   814 E tombstoned: Traces for pid 21767 written to: trace_30_21767_2027-01-01-11-48-04
1959003:01-01 11:48:04.628 10344 21767 21768 I com.study.focus: Wrote stack traces to tombstoned
1959004-01-01 11:48:04.629  1000  1656 22116 I NtAnrHelper[DumpPidsTraceTask](21767): execute cost 593 ms
1959005-01-01 11:48:04.668  1002  2160  2558 W BluetoothMetricsLogger: MetricsLogger isn't initialized
1959006-01-01 11:48:04.668  1002  2160  2558 W BluetoothMetricsLogger: MetricsLogger isn't initialized
1959007-01-01 11:48:04.000  1000  3008  3008 I instant_current: cic_idx:0
1959008-01-01 11:48:04.056  1000   502   502 I servicemanager: Notifying apexservice they don't (previously: do) have clients when we now have no record of a client
1959009-01-01 11:48:04.057  root 22127 22127 I AidlLazyServiceRegistrar: Process has 0 (of 1 available) client(s) in use after notification apexservice has clients: 0
1959010-01-01 11:48:04.057  root 22127 22127 I AidlLazyServiceRegistrar: Trying to shut down the service. No clients in use for any service in process.
1959011-01-01 11:48:04.058  1000   502   502 I servicemanager: Caller(pid=22111,uid=0,sid=u:r:apexd:s0) Unregistering apexservice
1959012-01-01 11:48:04.058  1000   502   502 I BpBinder: onLastStrongRef automatically unlinking death recipients:
1959013-01-01 11:48:04.058  root 22127 22127 I AidlLazyServiceRegistrar: Unregistered all clients and exiting
1959014-01-01 11:48:04.072  root     1     1 I init    : Service 'apexd' (pid 22111) exited with status 0 oneshot service took 0.865000 seconds in background
1959015-01-01 11:48:04.072  root     1     1 I init    : Sending signal 9 to service 'apexd' (pid 22111) process group...
--
1959196-01-01 11:48:09.119 10151  4400 22299 I abpi    : (REDACTED) filterInvalidEvents pre-filter size=%s
1959197-01-01 11:48:09.119 10151  4400 22299 I abpi    : (REDACTED) post-filter events size=%s
1959198-01-01 11:48:09.126 10151  4400 22297 I abpi    : (REDACTED) filterInvalidEvents pre-filter size=%s
1959199-01-01 11:48:09.126 10151  4400 22297 I abpi    : (REDACTED) post-filter events size=%s
1959200-01-01 11:48:08.647  root 13931 13931 I         : [name:spm&][SPM] mcusys was not off
1959201-01-01 11:48:08.647  root 13931 13931 I         : [name:spm&] Pending Wakeup Sources: disp_crtc0_wakelock
1959202-01-01 11:48:08.915  1000  1009  1009 I instant_current: cic_idx:0
1959203-01-01 11:48:08.919  1000  1009  1009 I instant_current: cic_idx:0
1959204-01-01 11:48:08.943  1000  1009  1009 W healthd : battery l=71 v=4075 t=31.0 h=2 st=3 c=-425700 fc=5067000 cc=268 chg=
1959205-01-01 11:48:08.963  1000  1009  1009 W HealthLoop: debug.nt.screen_brightness:6.282065
1959206-01-01 11:48:09.072  1000  1719  1719 I         : hang_detect HANG_KICK ( 300)
1959207-01-01 11:48:09.072  1000  1719  1719 I         : [Hang_Detect] hang_detect enabled 10
1959208:01-01 11:48:09.912  1000  1656  1715 W ActivityTaskManager: Activity destroy timeout for ActivityRecord{264873369 u0 com.study.focus/.MainActivity t343 f}}
1959209-01-01 11:48:09.915  1000  1656  1715 I ImeTracker: system_server:8264d3eb: onRequestHide at ORIGIN_SERVER reason IME_REQUESTED_CHANGED_LISTENER fromUser false