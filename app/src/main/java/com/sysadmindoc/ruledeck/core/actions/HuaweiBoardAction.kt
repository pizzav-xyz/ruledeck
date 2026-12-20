package com.sysadmindoc.ruledeck.core.actions

import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.opentasker.ui.charts.huawei.HuaweiBoardActivity

/**
 * `Huawei Band board` — open 健康 -- [727], the window everything else is reached from.
 *
 * Its own action rather than a flag on `huawei.charts`: the board is not a view of the data, it is
 * the way in to sixteen tasks, and one of the cards opens the charts. A mode of the thing it launches
 * is the wrong shape.
 */
class HuaweiBoardAction : Action {
    override val id = "huawei.board"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        HuaweiBoardActivity.open(ctx.app)
        return ActionResult.Success
    }
}
