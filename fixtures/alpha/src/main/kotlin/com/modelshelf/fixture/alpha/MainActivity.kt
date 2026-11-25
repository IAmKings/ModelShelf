package com.modelshelf.fixture.alpha

import com.modelshelf.testing.FixtureActivity

/** ��与另一个夹具**签名不同**，用来验证共享目录里的同一份模型包被两个 App 共用。 */
class MainActivity : FixtureActivity() {
    override val appLabel: String = "夹具 A"
}
