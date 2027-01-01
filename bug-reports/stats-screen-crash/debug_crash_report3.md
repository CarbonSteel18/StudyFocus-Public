~ $ unzip -p "$ZIP" 'bugreport-GalagaIND-BP2A.250605.031.A3-2027-01-01-12-16-10.txt' |
grep -a -n -B 12 -A 45 -E \
'FATAL EXCEPTION|AndroidRuntime.*com.study.focus|Process: com.study.focus|Fatal signal.*com.study.focus' |
tail -n 220
1901734-01-01 12:17:30.030  root 21980 21980 I [wlan][21980]soc7_0ForceEnableHostCsrIrq: (HAL INFO) RD 0x7c0601a4 = 00000000
1901735-01-01 12:17:30.030  root 21980 21980 I [wlan][21980]soc7_0ForceEnableHostCsrIrq: (HAL INFO) WR 0x7c0601a4 = 00000001
1901736-01-01 12:17:30.031  root 21980 21980 I [wlan][21980]soc7_0ForceEnableHostCsrIrq: (HAL INFO) RD 0x7c011000 = 02050401
1901737-01-01 12:17:30.032  root 21980 21980 I [wlan][21980]soc7_0ForceEnableHostCsrIrq: (HAL INFO) RD 0x7c001210 = 00010002
1901738-01-01 12:17:30.032  root 21980 21980 I [wlan][21980]soc7_0ForceEnableHostCsrIrq: (HAL INFO) RD 0x7c001600 = 000003ff
1901739-01-01 12:17:30.032  root 21980 21980 I [wlan][21980]soc7_0ForceEnableHostCsrIrq: (HAL INFO) WR 0x7c001600 = 0x3FF
1901740-01-01 12:17:30.032  root 21980 21980 I [wlan][21980]soc7_0ForceEnableHostCsrIrq: (HAL INFO) RD 0x7c001600 = 000003ff
1901741-01-01 12:17:30.032  root 21980 21980 I [wlan][21980]soc7_0ForceEnableHostCsrIrq: (HAL INFO) RD 0x7c0601a4 = 00000001
1901742-01-01 12:17:30.032  root 21980 21980 I [wlan][21980]soc7_0ForceEnableHostCsrIrq: (HAL INFO) WR 0x7c0601a4 = 00000000
1901743-01-01 12:17:30.035  root 21979 21979 I [wlan][21979]statsParseARPInfo: (RX INFO) <RX> Arp Req From IP: 192.***.***.1 SSN:1304
1901744-01-01 12:17:30.035  root 21979 21979 I [wlan][21979]statsParseARPInfo: (RX INFO) <RX> Arp Req From IP: 192.***.***.1 SSN:1305
1901745:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime: FATAL EXCEPTION: main
1901746:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime: Process: com.study.focus, PID: 6281
1901747-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime: java.lang.IllegalStateException: The specified child already has a parent. You must call removeView() on the child's parent first.
1901748-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.view.ViewGroup.addViewInner(ViewGroup.java:5385)
1901749-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.view.ViewGroup.addView(ViewGroup.java:5208)
1901750-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.view.ViewGroup.addView(ViewGroup.java:5148)
1901751-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.view.ViewGroup.addView(ViewGroup.java:5120)
1901752:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.study.focus.MainActivity.addAnalyticsDashboard(MainActivity.kt:1647)
1901753:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.study.focus.MainActivity.stats(MainActivity.kt:1554)
1901754:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.study.focus.MainActivity.show(MainActivity.kt:721)
1901755:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.study.focus.MainActivity.access$show(MainActivity.kt:148)
1901756:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.study.focus.MainActivity$show$3.invoke(MainActivity.kt:679)
1901757:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.study.focus.MainActivity$show$3.invoke(MainActivity.kt:679)
1901758:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.study.focus.MainActivity.sectionSwitch$lambda$44$lambda$42$lambda$41(MainActivity.kt:808)
1901759:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.study.focus.MainActivity.$r8$lambda$babnqLIw-morCJ3XL91XxMoIwVo(MainActivity.kt:0)
1901760:01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.study.focus.MainActivity$$ExternalSyntheticLambda6.onClick(D8$$SyntheticClass:0)
1901761-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.view.View.performClick(View.java:8130)
1901762-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.view.View.performClickInternal(View.java:8103)
1901763-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.view.View.-$$Nest$mperformClickInternal(View.java:0)
1901764-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.view.View$PerformClick.run(View.java:31835)
1901765-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.os.Handler.handleCallback(Handler.java:995)
1901766-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.os.Handler.dispatchMessage(Handler.java:103)
1901767-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.os.Looper.loopOnce(Looper.java:283)
1901768-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.os.Looper.loop(Looper.java:392)
1901769-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at android.app.ActivityThread.main(ActivityThread.java:9231)
1901770-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at java.lang.reflect.Method.invoke(Native Method)
1901771-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:633)
1901772-01-01 12:17:30.847 10344  6281  6281 E AndroidRuntime:  at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1026)
1901773-01-01 12:17:30.848  1000  1656  3814 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus pid=6281 activityId:6281 state:3
1901774-01-01 12:17:30.848  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1901775-01-01 12:17:30.848  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus pid: 6281 uid: 10344 state: 3
1901776-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus, pid=6281, uid=10344, state:DEAD, fps:-1, win:1
1901777-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 6
1901778-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1901779-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1901780-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[2] com.android.systemui/com.android.systemui._230205555, pid:2007, fps:-1, isMultiWindow:1
1901781-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[3] com.android.systemui/com.android.systemui._25243164, pid:2007, fps:120, isMultiWindow:1
1901782-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[4] com.android.systemui/com.android.systemui._74410278, pid:2007, fps:120, isMultiWindow:1
1901783-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[5] com.android.systemui/com.android.systemui._139880563, pid:2007, fps:120, isMultiWindow:1
1901784-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [getForegroundAPPCount] 6
1901785-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyAPPstate] pack:com.study.focus, pid:6281, STATE_DEAD
1901786-01-01 12:17:30.848  1000  1028  1028 I MTK_APPList: [notifyNetdUID] 10344
1901787-01-01 12:17:30.849  1000  1028  1028 I MTK_APPList: [notifyPID] 6281
1901788-01-01 12:17:30.849  root  1034  1125 I libPowerHal: [perfSetSysInfo] pid type:24, 6281
1901789-01-01 12:17:30.851  1000  1656  3814 W ActivityTaskManager:   Force finishing activity com.study.focus/.MainActivity
1901790-01-01 12:17:30.046  1000   502   502 E SELinux : avc:  denied  { find } for pid=1656 uid=1000 name=vendor.mediatek.hardware.gpuserv.IGpuService/default scontext=u:r:system_server:s0 tcontext=u:object_r:mtk_hal_gpuserv_service:s0 tclass=service_manager permissive=0
1901791-01-01 12:17:30.852 10198  2007  2085 W BoostModuleDispatcher: Not found identify scenario.
1901792-01-01 12:17:30.853  1000  1059  2924 I BpBinder: onLastStrongRef automatically unlinking death recipients:
1901793-01-01 12:17:30.853  1000  1656  3814 I PowerHalWrapper: amsBoostNotify pid:6281,activity:com.study.focus.MainActivity, package:com.study.focus, mProcessCreatePackcom.study.focus
1901794-01-01 12:17:30.853  1000  1656  3814 I PowerHalWrapper: state: 0
1901795-01-01 12:17:30.854  1000  1656  3814 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus.MainActivity pid=6281 activityId:13105943 state:0
1901796-01-01 12:17:30.854  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1901797-01-01 12:17:30.854  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus.MainActivity pid: 6281 uid: 10344 state: 0
1901798-01-01 12:17:30.854  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus.MainActivity, pid=6281, uid=10344, state:PAUSED, fps:-1, win:1
1901799-01-01 12:17:30.854  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 6
1901800-01-01 12:17:30.854  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1901801-01-01 12:17:30.854  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1901802-01-01 12:17:30.854  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[2] com.android.systemui/com.android.systemui._230205555, pid:2007, fps:-1, isMultiWindow:1
1901803-01-01 12:17:30.854  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[3] com.android.systemui/com.android.systemui._25243164, pid:2007, fps:120, isMultiWindow:1
1901804-01-01 12:17:30.854  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[4] com.android.systemui/com.android.systemui._74410278, pid:2007, fps:120, isMultiWindow:1
1901805-01-01 12:17:30.854  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[5] com.android.systemui/com.android.systemui._139880563, pid:2007, fps:120, isMultiWindow:1
--
1904564-01-01 12:17:39.861  1000  1145  1145 I mtkpower_client: perf_lock_acq, hdl:86854, dur:2000, num:4, pid:1145, tid:1145
1904565-01-01 12:17:39.861  root  1034  1125 I libPowerHal: [perfLockAcq] idx:4 hdl:86979 hint:-1 pid:1145 tid:1145 duration:120 lock_user:touch_boost => ret_hdl:86979
1904566-01-01 12:17:39.861  root  1034  1125 I libPowerHal: [setClusterFreq] touch_boost set cpufreq[0] min:1800000 max:-1 cpufreq[1] min:900000 max:-1
1904567-01-01 12:17:39.861  root  1034  1125 I libPowerHal: [setClusterFreq]  set cpu_ctrl cpufreq: 1800000 -1 900000 -1
1904568-01-01 12:17:39.861  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1404100, param:0
1904569-01-01 12:17:39.861  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1404300, param:0
1904570-01-01 12:17:39.861  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1408100, param:0
1904571-01-01 12:17:39.861  1000  1145  1145 I mtkpower_client: ret_hdl:86854
1904572-01-01 12:17:39.862  root  1034  1125 I libPowerHal: [perfLockAcq] idx:3 hdl:86854 hint:-1 pid:1145 tid:1145 duration:2000 lock_user:touch_boost => ret_hdl:86854
1904573-01-01 12:17:39.862  root  1034  1125 I libPowerHal: [PU] scn:3, update
1904574-01-01 12:17:39.916 10344  6561  6561 I DMABUFHEAPS: Using DMA-BUF heap named: mtk_mm
1904575-01-01 12:17:39.926 10344  6561  6561 W HWUI    : Image decoding logging dropped!
1904576:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime: FATAL EXCEPTION: main
1904577:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime: Process: com.study.focus, PID: 6561
1904578-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime: java.lang.IllegalStateException: The specified child already has a parent. You must call removeView() on the child's parent first.
1904579-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.view.ViewGroup.addViewInner(ViewGroup.java:5385)
1904580-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.view.ViewGroup.addView(ViewGroup.java:5208)
1904581-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.view.ViewGroup.addView(ViewGroup.java:5148)
1904582-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.view.ViewGroup.addView(ViewGroup.java:5120)
1904583:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.study.focus.MainActivity.addAnalyticsDashboard(MainActivity.kt:1647)
1904584:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.study.focus.MainActivity.stats(MainActivity.kt:1554)
1904585:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.study.focus.MainActivity.show(MainActivity.kt:721)
1904586:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.study.focus.MainActivity.access$show(MainActivity.kt:148)
1904587:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.study.focus.MainActivity$show$3.invoke(MainActivity.kt:679)
1904588:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.study.focus.MainActivity$show$3.invoke(MainActivity.kt:679)
1904589:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.study.focus.MainActivity.sectionSwitch$lambda$44$lambda$42$lambda$41(MainActivity.kt:808)
1904590:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.study.focus.MainActivity.$r8$lambda$babnqLIw-morCJ3XL91XxMoIwVo(MainActivity.kt:0)
1904591:01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.study.focus.MainActivity$$ExternalSyntheticLambda6.onClick(D8$$SyntheticClass:0)
1904592-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.view.View.performClick(View.java:8130)
1904593-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.view.View.performClickInternal(View.java:8103)
1904594-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.view.View.-$$Nest$mperformClickInternal(View.java:0)
1904595-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.view.View$PerformClick.run(View.java:31835)
1904596-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.os.Handler.handleCallback(Handler.java:995)
1904597-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.os.Handler.dispatchMessage(Handler.java:103)
1904598-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.os.Looper.loopOnce(Looper.java:283)
1904599-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.os.Looper.loop(Looper.java:392)
1904600-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at android.app.ActivityThread.main(ActivityThread.java:9231)
1904601-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at java.lang.reflect.Method.invoke(Native Method)
1904602-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:633)
1904603-01-01 12:17:39.940 10344  6561  6561 E AndroidRuntime:  at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1026)
1904604-01-01 12:17:39.941  1000  1656  2377 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus pid=6561 activityId:6561 state:3
1904605-01-01 12:17:39.942  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1904606-01-01 12:17:39.942  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus pid: 6561 uid: 10344 state: 3
1904607-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus, pid=6561, uid=10344, state:DEAD, fps:-1, win:1
1904608-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 6
1904609-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1904610-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1904611-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[2] com.android.systemui/com.android.systemui._230205555, pid:2007, fps:-1, isMultiWindow:1
1904612-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[3] com.android.systemui/com.android.systemui._25243164, pid:2007, fps:120, isMultiWindow:1
1904613-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[4] com.android.systemui/com.android.systemui._74410278, pid:2007, fps:120, isMultiWindow:1
1904614-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[5] com.android.systemui/com.android.systemui._139880563, pid:2007, fps:120, isMultiWindow:1
1904615-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [getForegroundAPPCount] 6
1904616-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyAPPstate] pack:com.study.focus, pid:6561, STATE_DEAD
1904617-01-01 12:17:39.942  1000  1028  1028 I MTK_APPList: [notifyNetdUID] 10344
1904618-01-01 12:17:39.943  1000  1028  1028 I MTK_APPList: [notifyPID] 6561
1904619-01-01 12:17:39.943  root  1034  1125 I libPowerHal: [perfSetSysInfo] pid type:24, 6561
1904620-01-01 12:17:39.140  1000   502   502 E SELinux : avc:  denied  { find } for pid=1656 uid=1000 name=vendor.mediatek.hardware.gpuserv.IGpuService/default scontext=u:r:system_server:s0 tcontext=u:object_r:mtk_hal_gpuserv_service:s0 tclass=service_manager permissive=0
1904621-01-01 12:17:39.945  1000  1656  2377 W ActivityTaskManager:   Force finishing activity com.study.focus/.MainActivity
1904622-01-01 12:17:39.947 10198  2007  2085 W BoostModuleDispatcher: Not found identify scenario.
1904623-01-01 12:17:39.948  1000  1656  2377 I PowerHalWrapper: amsBoostNotify pid:6561,activity:com.study.focus.MainActivity, package:com.study.focus, mProcessCreatePackcom.study.focus
1904624-01-01 12:17:39.948  1000  1656  2377 I PowerHalWrapper: state: 0
1904625-01-01 12:17:39.948  1000  1656  2377 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus.MainActivity pid=6561 activityId:196769180 state:0
1904626-01-01 12:17:39.948  1000  1059  1138 I BpBinder: onLastStrongRef automatically unlinking death recipients:
1904627-01-01 12:17:39.948  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1904628-01-01 12:17:39.948  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus.MainActivity pid: 6561 uid: 10344 state: 0
1904629-01-01 12:17:39.948  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus.MainActivity, pid=6561, uid=10344, state:PAUSED, fps:-1, win:1
1904630-01-01 12:17:39.948  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 6
1904631-01-01 12:17:39.948  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1904632-01-01 12:17:39.948  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1904633-01-01 12:17:39.948  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[2] com.android.systemui/com.android.systemui._230205555, pid:2007, fps:-1, isMultiWindow:1
1904634-01-01 12:17:39.948  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[3] com.android.systemui/com.android.systemui._25243164, pid:2007, fps:120, isMultiWindow:1
1904635-01-01 12:17:39.948  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[4] com.android.systemui/com.android.systemui._74410278, pid:2007, fps:120, isMultiWindow:1
1904636-01-01 12:17:39.949  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[5] com.android.systemui/com.android.systemui._139880563, pid:2007, fps:120, isMultiWindow:1
--
1905612-01-01 12:17:42.682  1000  1145  1145 I mtkpower_client: perf_lock_acq, hdl:86854, dur:2000, num:4, pid:1145, tid:1145
1905613-01-01 12:17:42.682  root  1034  1125 I libPowerHal: [perfLockAcq] idx:4 hdl:86991 hint:-1 pid:1145 tid:1145 duration:120 lock_user:touch_boost => ret_hdl:86991
1905614-01-01 12:17:42.682  root  1034  1125 I libPowerHal: [setClusterFreq] touch_boost set cpufreq[0] min:1800000 max:-1 cpufreq[1] min:900000 max:-1
1905615-01-01 12:17:42.683  root  1034  1125 I libPowerHal: [setClusterFreq]  set cpu_ctrl cpufreq: 1800000 -1 900000 -1
1905616-01-01 12:17:42.683  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1404100, param:0
1905617-01-01 12:17:42.683  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1404300, param:0
1905618-01-01 12:17:42.683  root  1034  1125 I libPowerHal: [PE] touch_boost update cmd:1408100, param:0
1905619-01-01 12:17:42.683  1000  1145  1145 I mtkpower_client: ret_hdl:86854
1905620-01-01 12:17:42.683  root  1034  1125 I libPowerHal: [perfLockAcq] idx:3 hdl:86854 hint:-1 pid:1145 tid:1145 duration:2000 lock_user:touch_boost => ret_hdl:86854
1905621-01-01 12:17:42.683  root  1034  1125 I libPowerHal: [PU] scn:3, update
1905622-01-01 12:17:42.738 10344  6766  6766 I DMABUFHEAPS: Using DMA-BUF heap named: mtk_mm
1905623-01-01 12:17:42.746 10344  6766  6766 W HWUI    : Image decoding logging dropped!
1905624:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime: FATAL EXCEPTION: main
1905625:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime: Process: com.study.focus, PID: 6766
1905626-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime: java.lang.IllegalStateException: The specified child already has a parent. You must call removeView() on the child's parent first.
1905627-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.view.ViewGroup.addViewInner(ViewGroup.java:5385)
1905628-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.view.ViewGroup.addView(ViewGroup.java:5208)
1905629-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.view.ViewGroup.addView(ViewGroup.java:5148)
1905630-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.view.ViewGroup.addView(ViewGroup.java:5120)
1905631:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.study.focus.MainActivity.addAnalyticsDashboard(MainActivity.kt:1647)
1905632:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.study.focus.MainActivity.stats(MainActivity.kt:1554)
1905633:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.study.focus.MainActivity.show(MainActivity.kt:721)
1905634:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.study.focus.MainActivity.access$show(MainActivity.kt:148)
1905635:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.study.focus.MainActivity$show$3.invoke(MainActivity.kt:679)
1905636:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.study.focus.MainActivity$show$3.invoke(MainActivity.kt:679)
1905637:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.study.focus.MainActivity.sectionSwitch$lambda$44$lambda$42$lambda$41(MainActivity.kt:808)
1905638:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.study.focus.MainActivity.$r8$lambda$babnqLIw-morCJ3XL91XxMoIwVo(MainActivity.kt:0)
1905639:01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.study.focus.MainActivity$$ExternalSyntheticLambda6.onClick(D8$$SyntheticClass:0)
1905640-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.view.View.performClick(View.java:8130)
1905641-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.view.View.performClickInternal(View.java:8103)
1905642-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.view.View.-$$Nest$mperformClickInternal(View.java:0)
1905643-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.view.View$PerformClick.run(View.java:31835)
1905644-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.os.Handler.handleCallback(Handler.java:995)
1905645-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.os.Handler.dispatchMessage(Handler.java:103)
1905646-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.os.Looper.loopOnce(Looper.java:283)
1905647-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.os.Looper.loop(Looper.java:392)
1905648-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at android.app.ActivityThread.main(ActivityThread.java:9231)
1905649-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at java.lang.reflect.Method.invoke(Native Method)
1905650-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:633)
1905651-01-01 12:17:42.755 10344  6766  6766 E AndroidRuntime:  at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1026)
1905652-01-01 12:17:42.755  1000  1656  2268 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus pid=6766 activityId:6766 state:3
1905653-01-01 12:17:42.756  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1905654-01-01 12:17:42.756  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus pid: 6766 uid: 10344 state: 3
1905655-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus, pid=6766, uid=10344, state:DEAD, fps:-1, win:1
1905656-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 6
1905657-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1905658-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1905659-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[2] com.android.systemui/com.android.systemui._230205555, pid:2007, fps:-1, isMultiWindow:1
1905660-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[3] com.android.systemui/com.android.systemui._25243164, pid:2007, fps:120, isMultiWindow:1
1905661-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[4] com.android.systemui/com.android.systemui._74410278, pid:2007, fps:120, isMultiWindow:1
1905662-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[5] com.android.systemui/com.android.systemui._139880563, pid:2007, fps:120, isMultiWindow:1
1905663-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [getForegroundAPPCount] 6
1905664-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyAPPstate] pack:com.study.focus, pid:6766, STATE_DEAD
1905665-01-01 12:17:42.756  1000  1028  1028 I MTK_APPList: [notifyNetdUID] 10344
1905666-01-01 12:17:42.757  1000  1028  1028 I MTK_APPList: [notifyPID] 6766
1905667-01-01 12:17:42.757  root  1034  1125 I libPowerHal: [perfSetSysInfo] pid type:24, 6766
1905668-01-01 12:17:41.954  1000   502   502 E SELinux : avc:  denied  { find } for pid=1656 uid=1000 name=vendor.mediatek.hardware.gpuserv.IGpuService/default scontext=u:r:system_server:s0 tcontext=u:object_r:mtk_hal_gpuserv_service:s0 tclass=service_manager permissive=0
1905669-01-01 12:17:42.759  1000  1656  2268 W ActivityTaskManager:   Force finishing activity com.study.focus/.MainActivity
1905670-01-01 12:17:42.760 10198  2007  2085 W BoostModuleDispatcher: Not found identify scenario.
1905671-01-01 12:17:42.761  1000  1656  2268 I PowerHalWrapper: amsBoostNotify pid:6766,activity:com.study.focus.MainActivity, package:com.study.focus, mProcessCreatePackcom.study.focus
1905672-01-01 12:17:42.761  1000  1656  2268 I PowerHalWrapper: state: 0
1905673-01-01 12:17:42.761  1000  1656  2268 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus.MainActivity pid=6766 activityId:23964252 state:0
1905674-01-01 12:17:42.761  1000  1059  1139 I BpBinder: onLastStrongRef automatically unlinking death recipients:
1905675-01-01 12:17:42.761  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1905676-01-01 12:17:42.761  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus.MainActivity pid: 6766 uid: 10344 state: 0
1905677-01-01 12:17:42.761  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus.MainActivity, pid=6766, uid=10344, state:PAUSED, fps:-1, win:1
1905678-01-01 12:17:42.761  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 6
1905679-01-01 12:17:42.761  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1905680-01-01 12:17:42.761  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1905681-01-01 12:17:42.761  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[2] com.android.systemui/com.android.systemui._230205555, pid:2007, fps:-1, isMultiWindow:1
1905682-01-01 12:17:42.761  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[3] com.android.systemui/com.android.systemui._25243164, pid:2007, fps:120, isMultiWindow:1
1905683-01-01 12:17:42.761  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[4] com.android.systemui/com.android.systemui._74410278, pid:2007, fps:120, isMultiWindow:1
1905684-01-01 12:17:42.761  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[5] com.android.systemui/com.android.systemui._139880563, pid:2007, fps:120, isMultiWindow:1
~ $