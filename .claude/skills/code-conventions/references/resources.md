## Resources

### Strings

Strings live in `core/strings/src/commonMain/composeResources/values/strings.xml` in :core:string
module.

Group entries in `strings.xml` by feature under a `<!-- Feature name -->` comment, in the
same order the features appear. `app_name` is the one exception to the naming rule.

Two things are *not* UI strings and must stay hardcoded: test tags and non-textual glyphs
used as icons. Test tags live in a `<Feature>Tags` object — `MainMenuTags`, `AddManualTags`,
`OtpTags`, `RootTags` — in its own file in the same `…ui` package as the UI that applies them,
and stay public so end-to-end tests can address nodes without repeating the literals.

Gradle's `api()` and `export()` can be used for tags that need to be exported to the iOS

#### Strings naming

Three underscore-separated parts: **feature** + **UI element** + **text type/purpose**.

```
main_menu_add_button_label
add_manual_additional_properties_title
add_manual_type_hotp_label
user_profile_general_info_title
transactions_header_description
```
