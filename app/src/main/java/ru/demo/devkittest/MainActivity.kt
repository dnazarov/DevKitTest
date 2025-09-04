package ru.demo.devkittest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yandex.div.DivDataTag
import com.yandex.div.core.Div2Context
import com.yandex.div.core.DivConfiguration
import com.yandex.div.core.DivConfiguration.*
import com.yandex.div.core.view2.Div2View
import com.yandex.div.data.DivParsingEnvironment
import com.yandex.div.json.ParsingErrorLogger
import ru.demo.devkittest.ui.theme.DevKitTestTheme
import com.yandex.div.picasso.PicassoDivImageLoader
import com.yandex.div2.DivData
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private val assetReader = AssetReader(this)

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)


//        val imageLoader = PicassoDivImageLoader(context =applicationContext)
        enableEdgeToEdge()

        val divContext = Div2Context(
            baseContext = this,
            configuration = createDivConfiguration(),
            lifecycleOwner = this
        )

        val divJson = assetReader.read("sample.json")
        val divData = divJson.asDiv2DataWithTemplates()
        val templatesJson = divJson.optJSONObject("templates")
        val cardJson = divJson.getJSONObject("card")

        val divView = Div2ViewFactory(divContext, templatesJson).createView(cardJson)

//        val div2View = Div2View(divContext)
//        divView.setData(divData, DivDataTag("23456"))

        setContent {
            DevKitTestTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    divView
                }
            }
        }
    }

    private fun createDivConfiguration(): DivConfiguration {
        return Builder(PicassoDivImageLoader(this))
            .actionHandler(SampleDivActionHandler())
            .supportHyphenation(true)
            .visualErrorsEnabled(true)
            .build()
    }

    fun JSONObject.asDiv2DataWithTemplates(): DivData {
        val templates = getJSONObject("templates")
        val card = getJSONObject("card")
        val environment = DivParsingEnvironment(ParsingErrorLogger.LOG)
        environment.parseTemplates(templates)
        return DivData(environment, card)
    }
}


