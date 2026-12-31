package com.example.neoncalc
import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import kotlin.math.*
class MainActivity : Activity() {
 private lateinit var screen:TextView; private lateinit var hint:TextView
 private var value="0"; private var fresh=true; private val history=mutableListOf<String>()
 private val mint=Color.rgb(90,220,190)
 private val keys=listOf("AC","⌫","%","÷","7","8","9","×","4","5","6","−","1","2","3","+","±","0",".","=","sin","cos","tan","√","ln","log","x²","π")
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=Color.rgb(12,16,24);window.navigationBarColor=Color.rgb(12,16,24);ui()}
 private fun ui(){
  val root=LinearLayout(this).apply{orientation=1;setPadding(16,24,16,12);setBackgroundColor(Color.rgb(12,16,24))}
  root.addView(TextView(this).apply{text="NEON / CALC";textSize=15f;setTextColor(mint)})
  hint=TextView(this).apply{text="READY";textSize=14f;gravity=Gravity.END;setTextColor(Color.LTGRAY);setPadding(0,42,0,6)};root.addView(hint)
  screen=TextView(this).apply{text=value;textSize=42f;gravity=Gravity.END;setTextColor(Color.WHITE);setPadding(0,0,0,22)};root.addView(screen)
  val grid=GridLayout(this).apply{columnCount=4;rowCount=7}
  keys.forEach{k->val b=Button(this).apply{text=k;isAllCaps=false;textSize=if(k.length>2)13f else 19f;setTextColor(if(k in listOf("=","+","−","×","÷"))Color.BLACK else Color.WHITE);backgroundTintList=android.content.res.ColorStateList.valueOf(if(k in listOf("=","+","−","×","÷"))mint else Color.rgb(29,38,52));setOnClickListener{press(k)}}
   grid.addView(b,GridLayout.LayoutParams().apply{width=0;height=0;columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);rowSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);setMargins(3,3,3,3)})}
  root.addView(grid,LinearLayout.LayoutParams(-1,0,1f))
  root.addView(TextView(this).apply{text="HISTORY · TAP TO VIEW";gravity=Gravity.CENTER;setTextColor(mint);setPadding(8,16,8,8);setOnClickListener{AlertDialog.Builder(this@MainActivity).setTitle("History").setItems(history.reversed().toTypedArray(),null).setPositiveButton("Close",null).show()}})
  setContentView(root)
 }
 private fun press(k:String){try{when(k){
  "AC"->{value="0";hint.text="READY";fresh=true}
  "⌫"->{value=if(value.length<=1)"0" else value.dropLast(1);fresh=false}
  "="->{val out=fmt(eval(value));hint.text="$value =";history.add("$value = $out");value=out;fresh=true}
  "±"->{value=if(value.startsWith("-"))value.drop(1) else "-$value"}
  "%"->{value=fmt(eval(value)/100.0)}
  "π"->append(Math.PI.toString())
  "√"->value=fmt(sqrt(eval(value)))
  "sin"->value=fmt(sin(Math.toRadians(eval(value))))
  "cos"->value=fmt(cos(Math.toRadians(eval(value))))
  "tan"->value=fmt(tan(Math.toRadians(eval(value))))
  "ln"->value=fmt(ln(eval(value)))
  "log"->value=fmt(log10(eval(value)))
  "x²"->value=fmt(eval(value).pow(2))
  else->append(k)
 }}catch(e:Exception){hint.text="Invalid expression"};screen.text=value}
 private fun append(s:String){if(fresh&&s.firstOrNull()?.isDigit()==true)value="0";fresh=false;value=if(value=="0"&&s!=".")s else value+s}
 private fun eval(src:String):Double{
  val s=src.replace("×","*").replace("÷","/").replace("−","-").replace("π",Math.PI.toString());var p=0
  fun ws(){while(p<s.length&&s[p].isWhitespace())p++}
  lateinit var expr:()->Double;lateinit var term:()->Double;lateinit var factor:()->Double
  factor={ws();when{p<s.length&&(s[p]=='+'||s[p]=='-')->{val sign=if(s[p++]=='-')-1.0 else 1.0;sign*factor()}
   p<s.length&&s[p]=='('->{p++;val x=expr();ws();if(p>=s.length||s[p++]!=')')error(") expected");x}
   else->{val st=p;while(p<s.length&&(s[p].isDigit()||s[p]=='.'))p++;if(st==p)error("number expected");s.substring(st,p).toDouble()}}}
  term={var x=factor();ws();while(p<s.length&&(s[p]=='*'||s[p]=='/')){val op=s[p++];val y=factor();x=if(op=='*')x*y else x/y;ws()};x}
  expr={var x=term();ws();while(p<s.length&&(s[p]=='+'||s[p]=='-')){val op=s[p++];val y=term();x=if(op=='+')x+y else x-y;ws()};x}
  val x=expr();ws();if(p!=s.length||!x.isFinite())error("invalid");return x
 }
 private fun fmt(x:Double):String{if(!x.isFinite())error("undefined");return java.math.BigDecimal(x.toString()).stripTrailingZeros().toPlainString()}
}
