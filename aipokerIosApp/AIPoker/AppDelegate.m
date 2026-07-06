#import "AppDelegate.h"
#import "AIPokerViewController.h"

@implementation AppDelegate

- (BOOL)application:(UIApplication *)application
    didFinishLaunchingWithOptions:(NSDictionary *)launchOptions {
    self.window = [[UIWindow alloc] initWithFrame:UIScreen.mainScreen.bounds];
    AIPokerViewController *home = [[AIPokerViewController alloc]
        initWithPageName:@"AIPokerHome"
        pageData:@{}];
    self.window.rootViewController = home;
    [self.window makeKeyAndVisible];
    return YES;
}

@end
