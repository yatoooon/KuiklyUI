var business = require('./business/aipoker.js')
var render = require('./lib/aipokerMiniApp.js')

if (typeof globalThis !== 'undefined') {
    globalThis.com = business.com;
    globalThis.callKotlinMethod = business.callKotlinMethod;
}

global.com = business.com;
global.callKotlinMethod = business.callKotlinMethod;

render.initApp()
