package com.kilitekrani.deneme

class PatternWallpaper : LockAwareWallpaper("desen") {
    override fun onCreateEngine(): Engine = PatternEngine()

    private inner class PatternEngine : LockAwareEngine() {
        private val renderer = PatternRenderer { report -> log(report) }

        override fun play() = renderer.play(surfaceHolder.surface)
        override fun stop() = renderer.stop()
        override fun drawStill() = renderer.drawStill(surfaceHolder.surface)

        override fun onSurfaceDestroyed(holder: android.view.SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            renderer.releaseSurface()
        }

        override fun onDestroy() {
            super.onDestroy()
            renderer.shutdown()
        }
    }
}
