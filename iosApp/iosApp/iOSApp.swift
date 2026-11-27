import UIKit
import SwiftUI
import Shared

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self)
    var appDelegate: AppDelegate

    var body: some Scene {
        WindowGroup {
            ContentView(
                rootComponent: appDelegate.rootComponent,
                backDispatcher: appDelegate.backDispatcher
            )
        }
    }
}

class WorkScope: Kotlinx_coroutines_coreCoroutineScope {
    let coroutineContext: KotlinCoroutineContext

    init(coroutineContext: KotlinCoroutineContext) {
        self.coroutineContext = coroutineContext
    }
}

class AppDelegate: NSObject, UIApplicationDelegate {
    private var stateKeeper = StateKeeperDispatcherKt.StateKeeperDispatcher(savedState: nil)

    let backDispatcher: BackDispatcher = BackDispatcherKt.BackDispatcher()

    lazy var appEntryPoint: AppEntryPoint = IosAppEntryPointKt.createIosAppEntryPoint()

    lazy var workScope = WorkScope(coroutineContext: appEntryPoint.computationDispatcher)

    let lifecycle = ApplicationLifecycle()

    lazy var rootComponent: RootComponent = appEntryPoint
        .rootEntryPointFactory
        .create(
            componentContext: DefaultComponentContext(
                lifecycle: lifecycle,
                stateKeeper: stateKeeper,
                instanceKeeper: nil,
                backHandler: backDispatcher
            )
        )
        .rootComponent

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        WorkSchedulerStartKt.startWorkScheduler(
            workScope: workScope,
            workScheduler: appEntryPoint.workScheduler,
            lifecycle: lifecycle
        )
        AppLockStartKt.startAppLock(
            lockScope: workScope,
            appLock: appEntryPoint.appLock,
            lifecycle: lifecycle
        )
        return true
    }

    func application(_ application: UIApplication, shouldSaveSecureApplicationState coder: NSCoder) -> Bool {
        stateKeeper.save().saveTo(coder: coder)
        return true
    }

    func application(_ application: UIApplication, shouldRestoreSecureApplicationState coder: NSCoder) -> Bool {
        stateKeeper = StateKeeperDispatcherKt.StateKeeperDispatcher(savedState: StateKeeperUtilsKt.restore(coder: coder))
        return true
    }
}
