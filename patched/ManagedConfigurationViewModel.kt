package com.bintianqi.owndroid.feature.applications

import android.content.RestrictionEntry
import android.content.RestrictionsManager
import android.os.Bundle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bintianqi.owndroid.MyApplication
import com.bintianqi.owndroid.PrivilegeHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ManagedConfigurationViewModel(val packageName:String,val application:MyApplication,val ph:PrivilegeHelper):ViewModel(){
 val restrictionsState=MutableStateFlow(emptyList<AppRestriction>())
 init{viewModelScope.launch(Dispatchers.IO){getRestrictionsWithoutCoroutine()}}
 private fun getRestrictionsWithoutCoroutine(){try{val rm=application.getSystemService(RestrictionsManager::class.java);ph.safeDpmCall{val bundle=dpm.getApplicationRestrictions(dar,packageName);restrictionsState.value=rm.getManifestRestrictions(packageName)?.mapNotNull{transformRestrictionEntry(it)}?.map{applyBundleValues(it,bundle);it}?:emptyList()}}catch(e:Exception){e.printStackTrace()}}
 fun setRestriction(item:AppRestriction){viewModelScope.launch(Dispatchers.IO){ph.safeDpmCall{dpm.setApplicationRestrictions(dar,packageName,transformAppRestriction(replaceByKey(restrictionsState.value,item)));getRestrictionsWithoutCoroutine()}}}
 fun clearRestrictions(){viewModelScope.launch(Dispatchers.IO){ph.safeDpmCall{dpm.setApplicationRestrictions(dar,packageName,Bundle());getRestrictionsWithoutCoroutine()}}}
 private fun transformRestrictionEntry(e:RestrictionEntry):AppRestriction?=when(e.type){
  RestrictionEntry.TYPE_INTEGER->AppRestriction.IntItem(e.key,e.title,e.description,null)
  RestrictionEntry.TYPE_STRING->AppRestriction.StringItem(e.key,e.title,e.description,null)
  RestrictionEntry.TYPE_BOOLEAN->AppRestriction.BooleanItem(e.key,e.title,e.description,null)
  RestrictionEntry.TYPE_CHOICE->AppRestriction.ChoiceItem(e.key,e.title,e.description,e.choiceEntries,e.choiceValues,null)
  RestrictionEntry.TYPE_MULTI_SELECT->AppRestriction.MultiSelectItem(e.key,e.title,e.description,e.choiceEntries,e.choiceValues,null)
  RestrictionEntry.TYPE_NULL->AppRestriction.HiddenItem(e.key,e.title,e.description,e.selectedString)
  RestrictionEntry.TYPE_BUNDLE->AppRestriction.BundleItem(e.key,e.title,e.description,e.restrictions?.mapNotNull{transformRestrictionEntry(it)}?:emptyList())
  RestrictionEntry.TYPE_BUNDLE_ARRAY->AppRestriction.BundleArrayItem(e.key,e.title,e.description,e.restrictions?.flatMap{x->x.restrictions?.mapNotNull{transformRestrictionEntry(it)}?:emptyList()}?:emptyList(),null)
  else->null}
 @Suppress("DEPRECATION") private fun applyBundleValues(i:AppRestriction,b:Bundle){when(i){
  is AppRestriction.BooleanItem->if(b.containsKey(i.key))i.value=b.getBoolean(i.key)
  is AppRestriction.StringItem->if(b.containsKey(i.key))i.value=b.getString(i.key)
  is AppRestriction.IntItem->if(b.containsKey(i.key))i.value=b.getInt(i.key)
  is AppRestriction.ChoiceItem->if(b.containsKey(i.key))i.value=b.getString(i.key)
  is AppRestriction.MultiSelectItem->if(b.containsKey(i.key))i.value=b.getStringArray(i.key)
  is AppRestriction.HiddenItem->if(b.containsKey(i.key))i.value=b.getString(i.key)
  is AppRestriction.BundleItem->b.getBundle(i.key)?.let{n->i.children.forEach{applyBundleValues(it,n)}}
  is AppRestriction.BundleArrayItem->if(b.containsKey(i.key))i.value=b.getParcelableArray(i.key)?.mapNotNull{it as? Bundle}?.toTypedArray()}}
 private fun replaceByKey(list:List<AppRestriction>,item:AppRestriction):List<AppRestriction>=list.map{r->when{r.key==item.key&&r::class==item::class->item;r is AppRestriction.BundleItem->r.copy(children=replaceByKey(r.children,item));else->r}}
 private fun transformAppRestriction(list:List<AppRestriction>):Bundle{val b=Bundle();for(r in list){when(r){
  is AppRestriction.IntItem->r.value?.let{b.putInt(r.key,it)}
  is AppRestriction.StringItem->r.value?.let{b.putString(r.key,it)}
  is AppRestriction.BooleanItem->r.value?.let{b.putBoolean(r.key,it)}
  is AppRestriction.ChoiceItem->r.value?.let{b.putString(r.key,it)}
  is AppRestriction.MultiSelectItem->r.value?.let{b.putStringArray(r.key,it)}
  is AppRestriction.HiddenItem->r.value?.let{b.putString(r.key,it)}
  is AppRestriction.BundleItem->{val child=transformAppRestriction(r.children);if(!child.isEmpty)b.putBundle(r.key,child)}
  is AppRestriction.BundleArrayItem->r.value?.let{b.putParcelableArray(r.key,it)}}};return b}
 override fun onCleared(){viewModelScope.cancel();super.onCleared()}
}
