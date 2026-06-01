package mx.unam
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import mx.unam.video.Laboratorio_7_activity

class MainActivity : AppCompatActivity(),NavigationView.OnNavigationItemSelectedListener {
    private lateinit var drawer: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        inicioToolsBar()
    }
    private fun inicioToolsBar(){
        val toolbar:Toolbar=findViewById(R.id.toolbar_main)
        setSupportActionBar(toolbar)
        drawer=findViewById(R.id.drawer_layout)
        val toggle=ActionBarDrawerToggle(this, drawer,toolbar,R.string.abrir,R.string.cerrar)
        drawer.addDrawerListener(toggle)
        toggle.syncState()
        toolbar.setNavigationIcon(R.drawable.unam_32)
        iniciarNavegacionView()
    }
    private fun iniciarNavegacionView(){
        val navegacionView: NavigationView =findViewById(R.id.nav_view)
        navegacionView.setNavigationItemSelectedListener(this)
        val headerView: View =LayoutInflater.from(this).inflate(R.layout.header_main,
            navegacionView,false)
        navegacionView.addHeaderView(headerView)
    }
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when(item.itemId) {
            R.id.linear_layout -> {
                startActivity(
                    Intent(
                        this,
                        Linear_layaout_activity::class.java
                    )
                )
            }

            R.id.laboratorio_1 -> {
                startActivity(
                    Intent(
                        this,
                        Laboratorio_1_acitivity::class.java
                    )

                )
            }

            R.id.laboratorio_2 -> {
                startActivity(
                    Intent(
                        this,
                        Laboratorio_2_activity::class.java
                    )
                )
            }

            R.id.laboratorio_3 -> {
                startActivity(
                    Intent(
                        this,
                        Laboratorio_3_activity::class.java
                    )
                )
            }

            R.id.laboratorio_4 -> {
                startActivity(
                    Intent(
                        this,
                        Laboratorio_4_activity::class.java
                    )
                )
            }

            R.id.laboratorio_5 -> {
                startActivity(
                    Intent(
                        this,
                        Laboratorio_5_activity::class.java
                    )
                )
            }
            R.id.laboratorio_6 -> {
                startActivity(
                    Intent(
                        this,
                        Laboratorio_6_activity::class.java
                    )
                )
            }
            R.id.laboratorio_7 -> {
                startActivity(
                    Intent(
                        this,
                        Laboratorio_7_activity::class.java
                    )
                )
            }
        }
        drawer.closeDrawer(GravityCompat.START)
        return true
    }
}