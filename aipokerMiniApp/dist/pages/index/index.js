var business = require('../../business/aipoker.js')
var render = require('../../lib/aipokerMiniApp.js')

global.com = business.com
global.callKotlinMethod = business.callKotlinMethod

render.renderView({
  pageName: 'AIPokerHome'
})
