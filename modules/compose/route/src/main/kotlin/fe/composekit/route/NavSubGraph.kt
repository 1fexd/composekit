package fe.composekit.route

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navigation
import kotlinx.serialization.Serializable
import kotlin.reflect.KType
import kotlin.reflect.full.starProjectedType
import kotlin.uuid.Uuid

@Serializable
public interface NavSubGraph<out T : Route, out S : Route> {
    public val subGraphRoute: T
    public val startDestination: S
    public val graph: NavGraphBuilder.(NavHostController) -> Unit
}

public interface Nav {
    public val graph: NavGraphBuilder.(NavHostController) -> Unit
}

public inline fun <reified T : Route, S : Route> NavGraphBuilder.attachSubGraph(
    page: NavSubGraph<T, S>,
    navController: NavHostController,
) {
    navigation<T>(
        startDestination = page.startDestination,
        typeMap = NavTypes.Types
    ) {
        page.graph(this, navController)
    }
}


public inline fun <reified N : Nav> NavGraphBuilder.attachNav(
    nav: N,
    navController: NavHostController
) {
    nav.graph(this, navController)
}

public object NavTypes {
    public val UuidType: NavType<Uuid> = UuidNavType
    public val Types: Map<KType, NavType<*>> by lazy {
        // startProjectedType reflection access does IO work, allow "warmup" to be ran on IO dispatcher
        mapOf(Uuid::class.starProjectedType to UuidType)
    }
}
