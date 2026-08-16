package com.bintianqi.owndroid.feature.applications

import android.os.Bundle

sealed class AppRestriction(open val key: String, open val title: String?, open val description: String?) {
    abstract fun isNull(): Boolean
    data class IntItem(override val key:String,override val title:String?,override val description:String?,var value:Int?):AppRestriction(key,title,description){override fun isNull()=value==null}
    data class StringItem(override val key:String,override val title:String?,override val description:String?,var value:String?):AppRestriction(key,title,description){override fun isNull()=value==null}
    data class BooleanItem(override val key:String,override val title:String?,override val description:String?,var value:Boolean?):AppRestriction(key,title,description){override fun isNull()=value==null}
    data class ChoiceItem(override val key:String,override val title:String?,override val description:String?,val entries:Array<String>,val entryValues:Array<String>,var value:String?):AppRestriction(key,title,description){override fun isNull()=value==null}
    data class MultiSelectItem(override val key:String,override val title:String?,override val description:String?,val entries:Array<String>,val entryValues:Array<String>,var value:Array<String>?):AppRestriction(key,title,description){override fun isNull()=value==null}
    data class HiddenItem(override val key:String,override val title:String?,override val description:String?,var value:String?):AppRestriction(key,title,description){override fun isNull()=value==null}
    data class BundleItem(override val key:String,override val title:String?,override val description:String?,val children:List<AppRestriction>):AppRestriction(key,title,description){override fun isNull()=children.all{it.isNull()}}
    data class BundleArrayItem(override val key:String,override val title:String?,override val description:String?,val schema:List<AppRestriction>,var value:Array<Bundle>?):AppRestriction(key,title,description){override fun isNull()=value==null}
}

data class MultiSelectEntry(val value:String,val title:String?,val selected:Boolean)
