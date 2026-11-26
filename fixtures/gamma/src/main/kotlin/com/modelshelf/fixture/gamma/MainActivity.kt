package com.modelshelf.fixture.gamma

import com.modelshelf.testing.FixtureActivity

/** 第四个夹具：与另外三个 App **签名不同**，验证同一份已发布包被四个 App 共用。 */
class MainActivity : FixtureActivity() {
    override val appLabel = "夹具 C"
}
