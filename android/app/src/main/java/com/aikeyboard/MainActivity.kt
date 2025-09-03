package com.aikeyboard

import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import com.facebook.react.ReactActivity
import com.facebook.react.ReactActivityDelegate
import com.facebook.react.defaults.DefaultNewArchitectureEntryPoint.fabricEnabled
import com.facebook.react.defaults.DefaultReactActivityDelegate

class MainActivity : ReactActivity() {

  /**
   * Returns the name of the main component registered from JavaScript. This is used to schedule
   * rendering of the component.
   */
  override fun getMainComponentName(): String = "AIKeyboard"
  
  /**
   * Create options menu with settings option
   */
  override fun onCreateOptionsMenu(menu: Menu): Boolean {
      menuInflater.inflate(R.menu.main_menu, menu)
      return true
  }
  
  /**
   * Handle menu item selections
   */
  override fun onOptionsItemSelected(item: MenuItem): Boolean {
      return when (item.itemId) {
          R.id.menu_settings -> {
              val intent = Intent(this, SettingsActivity::class.java)
              startActivity(intent)
              true
          }
          else -> super.onOptionsItemSelected(item)
      }
  }

  /**
   * Returns the instance of the [ReactActivityDelegate]. We use [DefaultReactActivityDelegate]
   * which allows you to enable New Architecture with a single boolean flags [fabricEnabled]
   */
  override fun createReactActivityDelegate(): ReactActivityDelegate =
      DefaultReactActivityDelegate(this, mainComponentName, fabricEnabled)
}
