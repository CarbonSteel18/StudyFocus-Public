~ $ ZIP="$HOME/storage/shared/Download/Telegram/bugreport-GalagaIND-BP2A.250605.031.A3-2027-01-02-09-47-44.zip"

ENTRY=$(unzip -Z1 "$ZIP" | grep -E 'bugreport.*\.txt$' | head -n 1)

echo "Report entry: $ENTRY"

unzip -p "$ZIP" "$ENTRY" |
grep -a -n -B 15 -A 60 -E \
'FATAL EXCEPTION|Process: com.study.focus|ANR in com.study.focus|Input dispatching timed out.*com.study.focus|com.study.focus.*not responding' |
tail -n 350 > "$HOME/studyfocus-latest-crash.txt"

cat "$HOME/studyfocus-latest-crash.txt"
Report entry: bugreport-GalagaIND-BP2A.250605.031.A3-2027-01-02-09-47-45.txt
1915044-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1915045-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.widget.LinearLayout.measureChildBeforeLayout(LinearLayout.java:1608)
1915046-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.widget.LinearLayout.measureVertical(LinearLayout.java:878)
1915047-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.widget.LinearLayout.onMeasure(LinearLayout.java:721)
1915048-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1915049-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1915050-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1915051-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at com.android.internal.policy.DecorView.onMeasure(DecorView.java:791)
1915052-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1915053-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.ViewRootImpl.performMeasure(ViewRootImpl.java:5189)
1915054-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.ViewRootImpl.measureHierarchy(ViewRootImpl.java:3528)
1915055-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:3841)
1915056-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:3213)
1915057-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:11085)
1915058-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1872)
1915059-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1881)
1915060-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.Choreographer.doCallbacks(Choreographer.java:1427)
1915061-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.Choreographer.doFrame(Choreographer.java:1311)
1915062-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:1848)
1915063-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.os.Handler.handleCallback(Handler.java:995)
1915064-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.os.Handler.dispatchMessage(Handler.java:103)
1915065-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.os.Looper.loopOnce(Looper.java:283)
1915066-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.os.Looper.loop(Looper.java:392)
1915067-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at android.app.ActivityThread.main(ActivityThread.java:9231)
1915068-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at java.lang.reflect.Method.invoke(Native Method)
1915069-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:633)
1915070-01-02 09:48:31.668 10344 25468 25468 E AndroidRuntime:  at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1026)
1915071-01-02 09:48:30.811  1000   502   502 E SELinux : avc:  denied  { find } for pid=1656 uid=1000 name=vendor.mediatek.hardware.gpuserv.IGpuService/default scontext=u:r:system_server:s0 tcontext=u:object_r:mtk_hal_gpuserv_service:s0 tclass=service_manager permissive=0
1915072-01-02 09:48:31.673  1000  1656  3799 W ActivityTaskManager:   Force finishing activity com.study.focus/.MainActivity
1915073-01-02 09:48:31.678  1000  1656  1656 E MBrainLocalService: notifyAppSwitch failed
1915074-01-02 09:48:30.817  1000   502   502 E SELinux : avc:  denied  { find } for pid=1656 uid=1000 name=vendor.mediatek.hardware.gpuserv.IGpuService/default scontext=u:r:system_server:s0 tcontext=u:object_r:mtk_hal_gpuserv_service:s0 tclass=service_manager permissive=0
1915075-01-02 09:48:31.729  1000  1656  3524 I ActivityManager: Process com.study.focus (pid 25468) has died: fg  TOP
1915076-01-02 09:48:31.740  1000  1656  1842 I WindowManager: WINDOW DIED Window{1bf649f u0 com.study.focus/com.study.focus.MainActivity}
1915077-01-02 09:48:31.741  1000  1656  1842 W WindowManager: Changing focus from Window{1bf649f u0 com.study.focus/com.study.focus.MainActivity EXITING} to Window{bedd1cc u0 com.nothing.launcher/com.android.searchlauncher.SearchLauncher} displayId=0 Callers=com.android.server.wm.RootWindowContainer.updateFocusedWindowLocked:494 com.android.server.wm.WindowManagerService.updateFocusedWindowLocked:6826 com.android.server.wm.WindowState.setupWindowForRemoveOnExit:2469 com.android.server.wm.WindowState.removeIfPossible:2416
1915078-01-02 09:48:31.746  1000  1656  2384 I WindowManager: WIN DEATH: Window{1bf649f u0 com.study.focus/com.study.focus.MainActivity EXITING}
1915079-01-02 09:48:31.753  1000  1656  3524 I START_DEBUG: remove ALL_TIMEOUT cleanup   ProcessRecord :ProcessRecord{d19d4ea 25468:com.study.focus/u0a344}
1915080-01-02 09:48:30.900  1000   502   502 E SELinux : avc:  denied  { find } for pid=1656 uid=1000 name=vendor.mediatek.hardware.gpuserv.IGpuService/default scontext=u:r:system_server:s0 tcontext=u:object_r:mtk_hal_gpuserv_service:s0 tclass=service_manager permissive=0
1915081-01-02 09:48:31.770  1000  1656  1656 E MBrainLocalService: notifyAppSwitch failed
--
1915365-01-02 09:48:34.244 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.openTypedAssetFile(ContentProvider.java:681)
1915366-01-02 09:48:34.244 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProviderNative.onTransact(ContentProviderNative.java:341)
1915367-01-02 09:48:34.244 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransactInternal(Binder.java:1441)
1915368-01-02 09:48:34.244 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransact(Binder.java:1385)
1915369-01-02 09:48:34.247  1000  1656  1712 I ActivityTaskManager: Displayed com.study.focus/.MainActivity for user 0: +204ms
1915370-01-02 09:48:34.251  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#55877 parentId=51187} producedId=115 frameNumber=1527 -> producedId=115 frameNumber=844
1915371-01-02 09:48:34.255 10210  3295  5655 E DatabaseUtils: Writing exception to parcel
1915372-01-02 09:48:34.255 10210  3295  5655 E DatabaseUtils: java.lang.SecurityException: Permission Denial: reading com.android.providers.media.MediaDocumentsProvider uri content://com.android.providers.media.documents/document/image%3A1000110108 from pid=25527, uid=10344 requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs
1915373-01-02 09:48:34.255 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider.enforceReadPermissionInner(ContentProvider.java:1061)
1915374-01-02 09:48:34.255 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.enforceReadPermission(ContentProvider.java:851)
1915375-01-02 09:48:34.255 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.enforceFilePermission(ContentProvider.java:841)
1915376-01-02 09:48:34.255 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.openTypedAssetFile(ContentProvider.java:681)
1915377-01-02 09:48:34.255 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProviderNative.onTransact(ContentProviderNative.java:341)
1915378-01-02 09:48:34.255 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransactInternal(Binder.java:1441)
1915379-01-02 09:48:34.255 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransact(Binder.java:1385)
1915380:01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime: FATAL EXCEPTION: main
1915381:01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime: Process: com.study.focus, PID: 25527
1915382-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime: java.lang.SecurityException: Permission Denial: reading com.android.providers.media.MediaDocumentsProvider uri content://com.android.providers.media.documents/document/image%3A1000110108 from pid=25527, uid=10344 requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs
1915383-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.os.Parcel.createExceptionOrNull(Parcel.java:3339)
1915384-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.os.Parcel.createException(Parcel.java:3323)
1915385-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.os.Parcel.readException(Parcel.java:3306)
1915386-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.database.DatabaseUtils.readExceptionFromParcel(DatabaseUtils.java:201)
1915387-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.database.DatabaseUtils.readExceptionWithFileNotFoundExceptionFromParcel(DatabaseUtils.java:164)
1915388-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.content.ContentProviderProxy.openTypedAssetFile(ContentProviderNative.java:814)
1915389-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.content.ContentResolver.openTypedAssetFileDescriptor(ContentResolver.java:2045)
1915390-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.content.ContentResolver.openTypedAssetFileDescriptor(ContentResolver.java:1983)
1915391-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.graphics.ImageDecoder$ContentResolverSource.createImageDecoder(ImageDecoder.java:285)
1915392-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.graphics.ImageDecoder.decodeDrawableImpl(ImageDecoder.java:1835)
1915393-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.graphics.ImageDecoder.decodeDrawable(ImageDecoder.java:1827)
1915394-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.widget.ImageView.getDrawableFromUri(ImageView.java:1019)
1915395-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.widget.ImageView.resolveUri(ImageView.java:988)
1915396-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.widget.ImageView.onMeasure(ImageView.java:1130)
1915397-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1915398-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1915399-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1915400-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1915401-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1915402-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1915403-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1915404-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1915405-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.widget.LinearLayout.measureChildBeforeLayout(LinearLayout.java:1608)
1915406-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.widget.LinearLayout.measureVertical(LinearLayout.java:878)
1915407-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.widget.LinearLayout.onMeasure(LinearLayout.java:721)
1915408-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1915409-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1915410-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1915411-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at com.android.internal.policy.DecorView.onMeasure(DecorView.java:791)
1915412-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1915413-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.ViewRootImpl.performMeasure(ViewRootImpl.java:5189)
1915414-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.ViewRootImpl.measureHierarchy(ViewRootImpl.java:3528)
1915415-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:3841)
1915416-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:3213)
1915417-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:11085)
1915418-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1872)
1915419-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1881)
1915420-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.Choreographer.doCallbacks(Choreographer.java:1427)
1915421-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.Choreographer.doFrame(Choreographer.java:1311)
1915422-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:1848)
1915423-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.os.Handler.handleCallback(Handler.java:995)
1915424-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.os.Handler.dispatchMessage(Handler.java:103)
1915425-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.os.Looper.loopOnce(Looper.java:283)
1915426-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.os.Looper.loop(Looper.java:392)
1915427-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at android.app.ActivityThread.main(ActivityThread.java:9231)
1915428-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at java.lang.reflect.Method.invoke(Native Method)
1915429-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:633)
1915430-01-02 09:48:34.256 10344 25527 25527 E AndroidRuntime:  at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1026)
1915431-01-02 09:48:34.257  1000  1656  3799 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus pid=25527 activityId:25527 state:3
1915432-01-02 09:48:34.257  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1915433-01-02 09:48:34.257  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus pid: 25527 uid: 10344 state: 3
1915434-01-02 09:48:34.257  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus, pid=25527, uid=10344, state:DEAD, fps:-1, win:1
1915435-01-02 09:48:34.257  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 7
1915436-01-02 09:48:34.257  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1915437-01-02 09:48:34.257  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1915438-01-02 09:48:34.257  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[2] com.android.systemui/com.android.systemui._230205555, pid:2007, fps:-1, isMultiWindow:1
1915439-01-02 09:48:34.257  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[3] com.android.systemui/com.android.systemui._25243164, pid:2007, fps:120, isMultiWindow:1
1915440-01-02 09:48:34.257  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[4] com.android.systemui/com.android.systemui._74410278, pid:2007, fps:120, isMultiWindow:1
1915441-01-02 09:48:34.257  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[5] com.android.systemui/com.android.systemui._139880563, pid:2007, fps:120, isMultiWindow:1
--
1917270-01-02 09:48:38.405 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransactInternal(Binder.java:1441)
1917271-01-02 09:48:38.405 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransact(Binder.java:1385)
1917272-01-02 09:48:38.408  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#55877 parentId=51187} producedId=115 frameNumber=1527 -> producedId=115 frameNumber=1096
1917273-01-02 09:48:38.416  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#55877 parentId=51187} producedId=115 frameNumber=1527 -> producedId=115 frameNumber=1097
1917274-01-02 09:48:38.422 shell 23733 25713 I dumpstate: Parsed the node: 6786
1917275-01-02 09:48:38.425  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#55877 parentId=51187} producedId=115 frameNumber=1527 -> producedId=115 frameNumber=1098
1917276-01-02 09:48:38.426 10210  3295  5655 E DatabaseUtils: Writing exception to parcel
1917277-01-02 09:48:38.426 10210  3295  5655 E DatabaseUtils: java.lang.SecurityException: Permission Denial: reading com.android.providers.media.MediaDocumentsProvider uri content://com.android.providers.media.documents/document/image%3A1000110108 from pid=25667, uid=10344 requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs
1917278-01-02 09:48:38.426 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider.enforceReadPermissionInner(ContentProvider.java:1061)
1917279-01-02 09:48:38.426 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.enforceReadPermission(ContentProvider.java:851)
1917280-01-02 09:48:38.426 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.enforceFilePermission(ContentProvider.java:841)
1917281-01-02 09:48:38.426 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.openTypedAssetFile(ContentProvider.java:681)
1917282-01-02 09:48:38.426 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProviderNative.onTransact(ContentProviderNative.java:341)
1917283-01-02 09:48:38.426 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransactInternal(Binder.java:1441)
1917284-01-02 09:48:38.426 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransact(Binder.java:1385)
1917285:01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime: FATAL EXCEPTION: main
1917286:01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime: Process: com.study.focus, PID: 25667
1917287-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime: java.lang.SecurityException: Permission Denial: reading com.android.providers.media.MediaDocumentsProvider uri content://com.android.providers.media.documents/document/image%3A1000110108 from pid=25667, uid=10344 requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs
1917288-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.os.Parcel.createExceptionOrNull(Parcel.java:3339)
1917289-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.os.Parcel.createException(Parcel.java:3323)
1917290-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.os.Parcel.readException(Parcel.java:3306)
1917291-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.database.DatabaseUtils.readExceptionFromParcel(DatabaseUtils.java:201)
1917292-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.database.DatabaseUtils.readExceptionWithFileNotFoundExceptionFromParcel(DatabaseUtils.java:164)
1917293-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.content.ContentProviderProxy.openTypedAssetFile(ContentProviderNative.java:814)
1917294-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.content.ContentResolver.openTypedAssetFileDescriptor(ContentResolver.java:2045)
1917295-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.content.ContentResolver.openTypedAssetFileDescriptor(ContentResolver.java:1983)
1917296-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.graphics.ImageDecoder$ContentResolverSource.createImageDecoder(ImageDecoder.java:285)
1917297-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.graphics.ImageDecoder.decodeDrawableImpl(ImageDecoder.java:1835)
1917298-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.graphics.ImageDecoder.decodeDrawable(ImageDecoder.java:1827)
1917299-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.widget.ImageView.getDrawableFromUri(ImageView.java:1019)
1917300-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.widget.ImageView.resolveUri(ImageView.java:988)
1917301-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.widget.ImageView.onMeasure(ImageView.java:1130)
1917302-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1917303-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1917304-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1917305-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1917306-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1917307-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1917308-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1917309-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1917310-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.widget.LinearLayout.measureChildBeforeLayout(LinearLayout.java:1608)
1917311-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.widget.LinearLayout.measureVertical(LinearLayout.java:878)
1917312-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.widget.LinearLayout.onMeasure(LinearLayout.java:721)
1917313-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1917314-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1917315-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1917316-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at com.android.internal.policy.DecorView.onMeasure(DecorView.java:791)
1917317-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1917318-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.ViewRootImpl.performMeasure(ViewRootImpl.java:5189)
1917319-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.ViewRootImpl.measureHierarchy(ViewRootImpl.java:3528)
1917320-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:3841)
1917321-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:3213)
1917322-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:11085)
1917323-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1872)
1917324-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1881)
1917325-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.Choreographer.doCallbacks(Choreographer.java:1427)
1917326-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.Choreographer.doFrame(Choreographer.java:1311)
1917327-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:1848)
1917328-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.os.Handler.handleCallback(Handler.java:995)
1917329-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.os.Handler.dispatchMessage(Handler.java:103)
1917330-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.os.Looper.loopOnce(Looper.java:283)
1917331-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.os.Looper.loop(Looper.java:392)
1917332-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at android.app.ActivityThread.main(ActivityThread.java:9231)
1917333-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at java.lang.reflect.Method.invoke(Native Method)
1917334-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:633)
1917335-01-02 09:48:38.429 10344 25667 25667 E AndroidRuntime:  at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1026)
1917336-01-02 09:48:38.432  1000  1656  3207 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus pid=25667 activityId:25667 state:3
1917337-01-02 09:48:38.433  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1917338-01-02 09:48:38.433  1000  1059  1059 E SurfaceFlinger: Out of order buffers detected for RequestedLayerState{com.nothing.launcher/com.android.searchlauncher.SearchLauncher#55877 parentId=51187} producedId=115 frameNumber=1527 -> producedId=115 frameNumber=1099
1917339-01-02 09:48:38.433  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus pid: 25667 uid: 10344 state: 3
1917340-01-02 09:48:38.433  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus, pid=25667, uid=10344, state:DEAD, fps:-1, win:1
1917341-01-02 09:48:38.433  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 7
1917342-01-02 09:48:38.433  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1917343-01-02 09:48:38.433  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1917344-01-02 09:48:38.433  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[2] com.android.systemui/com.android.systemui._230205555, pid:2007, fps:-1, isMultiWindow:1
1917345-01-02 09:48:38.433  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[3] com.android.systemui/com.android.systemui._25243164, pid:2007, fps:120, isMultiWindow:1
1917346-01-02 09:48:38.433  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[4] com.android.systemui/com.android.systemui._74410278, pid:2007, fps:120, isMultiWindow:1
--
1918600-01-02 09:48:42.322 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.openTypedAssetFile(ContentProvider.java:681)
1918601-01-02 09:48:42.322 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProviderNative.onTransact(ContentProviderNative.java:341)
1918602-01-02 09:48:42.322 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransactInternal(Binder.java:1441)
1918603-01-02 09:48:42.322 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransact(Binder.java:1385)
1918604-01-02 09:48:42.327  1000  1008  1415 W hwcomposer: [DRMDEV] paramIsSame(), id 15029, w 1080/1080, h 2392/2392, pitch 1088/1088, format 0x2/0x1, secure 0/0
1918605-01-02 09:48:42.328 shell 23733 25880 I dumpstate: Parsed the node: 8176
1918606-01-02 09:48:42.331 10210  3295  5655 E DatabaseUtils: Writing exception to parcel
1918607-01-02 09:48:42.331 10210  3295  5655 E DatabaseUtils: java.lang.SecurityException: Permission Denial: reading com.android.providers.media.MediaDocumentsProvider uri content://com.android.providers.media.documents/document/image%3A1000110108 from pid=25835, uid=10344 requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs
1918608-01-02 09:48:42.331 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider.enforceReadPermissionInner(ContentProvider.java:1061)
1918609-01-02 09:48:42.331 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.enforceReadPermission(ContentProvider.java:851)
1918610-01-02 09:48:42.331 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.enforceFilePermission(ContentProvider.java:841)
1918611-01-02 09:48:42.331 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.openTypedAssetFile(ContentProvider.java:681)
1918612-01-02 09:48:42.331 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProviderNative.onTransact(ContentProviderNative.java:341)
1918613-01-02 09:48:42.331 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransactInternal(Binder.java:1441)
1918614-01-02 09:48:42.331 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransact(Binder.java:1385)
1918615:01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime: FATAL EXCEPTION: main
1918616:01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime: Process: com.study.focus, PID: 25835
1918617-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime: java.lang.SecurityException: Permission Denial: reading com.android.providers.media.MediaDocumentsProvider uri content://com.android.providers.media.documents/document/image%3A1000110108 from pid=25835, uid=10344 requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs
1918618-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.os.Parcel.createExceptionOrNull(Parcel.java:3339)
1918619-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.os.Parcel.createException(Parcel.java:3323)
1918620-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.os.Parcel.readException(Parcel.java:3306)
1918621-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.database.DatabaseUtils.readExceptionFromParcel(DatabaseUtils.java:201)
1918622-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.database.DatabaseUtils.readExceptionWithFileNotFoundExceptionFromParcel(DatabaseUtils.java:164)
1918623-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.content.ContentProviderProxy.openTypedAssetFile(ContentProviderNative.java:814)
1918624-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.content.ContentResolver.openTypedAssetFileDescriptor(ContentResolver.java:2045)
1918625-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.content.ContentResolver.openTypedAssetFileDescriptor(ContentResolver.java:1983)
1918626-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.graphics.ImageDecoder$ContentResolverSource.createImageDecoder(ImageDecoder.java:285)
1918627-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.graphics.ImageDecoder.decodeDrawableImpl(ImageDecoder.java:1835)
1918628-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.graphics.ImageDecoder.decodeDrawable(ImageDecoder.java:1827)
1918629-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.widget.ImageView.getDrawableFromUri(ImageView.java:1019)
1918630-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.widget.ImageView.resolveUri(ImageView.java:988)
1918631-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.widget.ImageView.onMeasure(ImageView.java:1130)
1918632-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1918633-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1918634-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1918635-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1918636-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1918637-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1918638-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1918639-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1918640-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.widget.LinearLayout.measureChildBeforeLayout(LinearLayout.java:1608)
1918641-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.widget.LinearLayout.measureVertical(LinearLayout.java:878)
1918642-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.widget.LinearLayout.onMeasure(LinearLayout.java:721)
1918643-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1918644-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1918645-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1918646-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at com.android.internal.policy.DecorView.onMeasure(DecorView.java:791)
1918647-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1918648-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.ViewRootImpl.performMeasure(ViewRootImpl.java:5189)
1918649-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.ViewRootImpl.measureHierarchy(ViewRootImpl.java:3528)
1918650-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:3841)
1918651-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:3213)
1918652-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:11085)
1918653-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1872)
1918654-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1881)
1918655-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.Choreographer.doCallbacks(Choreographer.java:1427)
1918656-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.Choreographer.doFrame(Choreographer.java:1311)
1918657-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:1848)
1918658-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.os.Handler.handleCallback(Handler.java:995)
1918659-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.os.Handler.dispatchMessage(Handler.java:103)
1918660-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.os.Looper.loopOnce(Looper.java:283)
1918661-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.os.Looper.loop(Looper.java:392)
1918662-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at android.app.ActivityThread.main(ActivityThread.java:9231)
1918663-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at java.lang.reflect.Method.invoke(Native Method)
1918664-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:633)
1918665-01-02 09:48:42.332 10344 25835 25835 E AndroidRuntime:  at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1026)
1918666-01-02 09:48:42.333  1000  1656  3746 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus pid=25835 activityId:25835 state:3
1918667-01-02 09:48:42.333  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1918668-01-02 09:48:42.333  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus pid: 25835 uid: 10344 state: 3
1918669-01-02 09:48:42.333  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus, pid=25835, uid=10344, state:DEAD, fps:-1, win:1
1918670-01-02 09:48:42.333  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 7
1918671-01-02 09:48:42.333  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1918672-01-02 09:48:42.333  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1918673-01-02 09:48:42.333  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[2] com.android.systemui/com.android.systemui._230205555, pid:2007, fps:-1, isMultiWindow:1
1918674-01-02 09:48:42.333  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[3] com.android.systemui/com.android.systemui._25243164, pid:2007, fps:120, isMultiWindow:1
1918675-01-02 09:48:42.333  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[4] com.android.systemui/com.android.systemui._74410278, pid:2007, fps:120, isMultiWindow:1
1918676-01-02 09:48:42.333  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[5] com.android.systemui/com.android.systemui._139880563, pid:2007, fps:120, isMultiWindow:1
--
1919447-01-02 09:48:43.262 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.enforceFilePermission(ContentProvider.java:841)
1919448-01-02 09:48:43.262 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.openTypedAssetFile(ContentProvider.java:681)
1919449-01-02 09:48:43.262 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProviderNative.onTransact(ContentProviderNative.java:341)
1919450-01-02 09:48:43.262 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransactInternal(Binder.java:1441)
1919451-01-02 09:48:43.262 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransact(Binder.java:1385)
1919452-01-02 09:48:43.271  1000  1008  1415 W hwcomposer: [DRMDEV] paramIsSame(), id 15034, w 1080/1080, h 2392/2392, pitch 1088/1088, format 0x2/0x1, secure 0/0
1919453-01-02 09:48:43.272 10210  3295  5655 E DatabaseUtils: Writing exception to parcel
1919454-01-02 09:48:43.272 10210  3295  5655 E DatabaseUtils: java.lang.SecurityException: Permission Denial: reading com.android.providers.media.MediaDocumentsProvider uri content://com.android.providers.media.documents/document/image%3A1000110108 from pid=25916, uid=10344 requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs
1919455-01-02 09:48:43.272 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider.enforceReadPermissionInner(ContentProvider.java:1061)
1919456-01-02 09:48:43.272 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.enforceReadPermission(ContentProvider.java:851)
1919457-01-02 09:48:43.272 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.enforceFilePermission(ContentProvider.java:841)
1919458-01-02 09:48:43.272 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProvider$Transport.openTypedAssetFile(ContentProvider.java:681)
1919459-01-02 09:48:43.272 10210  3295  5655 E DatabaseUtils:   at android.content.ContentProviderNative.onTransact(ContentProviderNative.java:341)
1919460-01-02 09:48:43.272 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransactInternal(Binder.java:1441)
1919461-01-02 09:48:43.272 10210  3295  5655 E DatabaseUtils:   at android.os.Binder.execTransact(Binder.java:1385)
1919462:01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime: FATAL EXCEPTION: main
1919463:01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime: Process: com.study.focus, PID: 25916
1919464-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime: java.lang.SecurityException: Permission Denial: reading com.android.providers.media.MediaDocumentsProvider uri content://com.android.providers.media.documents/document/image%3A1000110108 from pid=25916, uid=10344 requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs
1919465-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.os.Parcel.createExceptionOrNull(Parcel.java:3339)
1919466-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.os.Parcel.createException(Parcel.java:3323)
1919467-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.os.Parcel.readException(Parcel.java:3306)
1919468-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.database.DatabaseUtils.readExceptionFromParcel(DatabaseUtils.java:201)
1919469-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.database.DatabaseUtils.readExceptionWithFileNotFoundExceptionFromParcel(DatabaseUtils.java:164)
1919470-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.content.ContentProviderProxy.openTypedAssetFile(ContentProviderNative.java:814)
1919471-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.content.ContentResolver.openTypedAssetFileDescriptor(ContentResolver.java:2045)
1919472-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.content.ContentResolver.openTypedAssetFileDescriptor(ContentResolver.java:1983)
1919473-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.graphics.ImageDecoder$ContentResolverSource.createImageDecoder(ImageDecoder.java:285)
1919474-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.graphics.ImageDecoder.decodeDrawableImpl(ImageDecoder.java:1835)
1919475-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.graphics.ImageDecoder.decodeDrawable(ImageDecoder.java:1827)
1919476-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.widget.ImageView.getDrawableFromUri(ImageView.java:1019)
1919477-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.widget.ImageView.resolveUri(ImageView.java:988)
1919478-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.widget.ImageView.onMeasure(ImageView.java:1130)
1919479-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1919480-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1919481-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1919482-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1919483-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1919484-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1919485-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1919486-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1919487-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.widget.LinearLayout.measureChildBeforeLayout(LinearLayout.java:1608)
1919488-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.widget.LinearLayout.measureVertical(LinearLayout.java:878)
1919489-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.widget.LinearLayout.onMeasure(LinearLayout.java:721)
1919490-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1919491-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.ViewGroup.measureChildWithMargins(ViewGroup.java:7139)
1919492-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.widget.FrameLayout.onMeasure(FrameLayout.java:194)
1919493-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at com.android.internal.policy.DecorView.onMeasure(DecorView.java:791)
1919494-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.View.measure(View.java:28682)
1919495-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.ViewRootImpl.performMeasure(ViewRootImpl.java:5189)
1919496-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.ViewRootImpl.measureHierarchy(ViewRootImpl.java:3528)
1919497-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:3841)
1919498-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:3213)
1919499-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:11085)
1919500-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1872)
1919501-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1881)
1919502-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.Choreographer.doCallbacks(Choreographer.java:1427)
1919503-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.Choreographer.doFrame(Choreographer.java:1311)
1919504-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:1848)
1919505-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.os.Handler.handleCallback(Handler.java:995)
1919506-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.os.Handler.dispatchMessage(Handler.java:103)
1919507-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.os.Looper.loopOnce(Looper.java:283)
1919508-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.os.Looper.loop(Looper.java:392)
1919509-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at android.app.ActivityThread.main(ActivityThread.java:9231)
1919510-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at java.lang.reflect.Method.invoke(Native Method)
1919511-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:633)
1919512-01-02 09:48:43.272 10344 25916 25916 E AndroidRuntime:  at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1026)
1919513-01-02 09:48:43.273  1000  1656  3746 I mtkpower_client: [PowerHal_Wrap_notifyAppState] com.study.focus/com.study.focus pid=25916 activityId:25916 state:3
1919514-01-02 09:48:42.414  1000   502   502 E SELinux : avc:  denied  { find } for pid=1656 uid=1000 name=vendor.mediatek.hardware.gpuserv.IGpuService/default scontext=u:r:system_server:s0 tcontext=u:object_r:mtk_hal_gpuserv_service:s0 tclass=service_manager permissive=0
1919515-01-02 09:48:43.274  1000  1028  1028 I IPCThreadState: oneway function results for code 2 on binder at 0xb400007ca42dc740 will be dropped but finished with status UNKNOWN_TRANSACTION
1919516-01-02 09:48:42.417  1000   502   502 E SELinux : avc:  denied  { find } for pid=1656 uid=1000 name=vendor.mediatek.hardware.gpuserv.IGpuService/default scontext=u:r:system_server:s0 tcontext=u:object_r:mtk_hal_gpuserv_service:s0 tclass=service_manager permissive=0
1919517-01-02 09:48:43.274  1000  1028  1028 I vendor.mediatek.hardware.mtkpower_applist-service.mediatek: packName: com.study.focus actName: com.study.focus pid: 25916 uid: 10344 state: 3
1919518-01-02 09:48:43.274  1000  1028  1028 I MTK_APPList: [notifyAPPstate] com.study.focus/com.study.focus, pid=25916, uid=10344, state:DEAD, fps:-1, win:1
1919519-01-02 09:48:43.274  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_count: 7
1919520-01-02 09:48:43.274  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[0] com.android.systemui/com.android.systemui._45957944, pid:2007, fps:-1, isMultiWindow:1
1919521-01-02 09:48:43.274  1000  1028  1028 I MTK_APPList: [notifyAPPstate] multi_resumed_app_info[1] com.android.systemui/com.android.systemui._48099589, pid:2007, fps:60, isMultiWindow:1
1919522-01-02 09:48:43.275  1000  1656  3746 W ActivityTaskManager:   Force finishing activity com.study.focus/.MainActivity
1919523-01-02 09:48:43.275 10198  2007  2085 W BoostModuleDispatcher: Not found identify scenario.