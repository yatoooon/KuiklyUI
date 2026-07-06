#import "AIPokerViewController.h"
#import <OpenKuiklyIOSRender/KuiklyRenderViewControllerBaseDelegator.h>

@interface AIPokerViewController () <KuiklyRenderViewControllerBaseDelegatorDelegate>
@property (nonatomic, strong) KuiklyRenderViewControllerBaseDelegator *delegator;
@end

@implementation AIPokerViewController

- (instancetype)initWithPageName:(NSString *)pageName
                        pageData:(NSDictionary *)pageData {
    self = [super init];
    if (self) {
        _delegator = [[KuiklyRenderViewControllerBaseDelegator alloc]
            initWithPageName:pageName
            pageData:pageData ?: @{}];
        _delegator.delegate = self;
    }
    return self;
}

- (void)viewDidLoad {
    [super viewDidLoad];
    self.view.backgroundColor = UIColor.blackColor;
    [self.delegator viewDidLoadWithView:self.view];
}

- (void)viewDidLayoutSubviews {
    [super viewDidLayoutSubviews];
    [self.delegator viewDidLayoutSubviews];
}

- (void)viewWillAppear:(BOOL)animated {
    [super viewWillAppear:animated];
    [self.delegator viewWillAppear];
}

- (void)viewDidAppear:(BOOL)animated {
    [super viewDidAppear:animated];
    [self.delegator viewDidAppear];
}

- (void)viewWillDisappear:(BOOL)animated {
    [super viewWillDisappear:animated];
    [self.delegator viewWillDisappear];
}

- (void)viewDidDisappear:(BOOL)animated {
    [super viewDidDisappear:animated];
    [self.delegator viewDidDisappear];
}

- (UIView *)createLoadingView {
    return [[UIView alloc] init];
}

- (UIView *)createErrorView {
    return [[UIView alloc] init];
}

- (void)fetchContextCodeWithPageName:(NSString *)pageName
                      resultCallback:(KuiklyContextCodeCallback)callback {
    if (callback) {
        callback(@"AIPokerShared", nil);
    }
}

@end
