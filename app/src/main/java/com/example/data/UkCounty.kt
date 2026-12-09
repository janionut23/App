package com.example.data

enum class UkCounty(
    val code: String,
    val displayName: String,
    val nation: HelplineRegion,
    val subAreaHint: String
) {
    // ==================== ENGLAND (All Ceremonial Counties) ====================
    GREATER_LONDON("GREATER_LONDON", "Greater London", HelplineRegion.ENGLAND, "All 32 London Boroughs & City"),
    GREATER_MANCHESTER("GREATER_MANCHESTER", "Greater Manchester", HelplineRegion.ENGLAND, "Manchester, Salford, Bolton, Trafford & Stockport"),
    WEST_MIDLANDS("WEST_MIDLANDS", "West Midlands", HelplineRegion.ENGLAND, "Birmingham, Coventry, Wolverhampton & Solihull"),
    WEST_YORKSHIRE("WEST_YORKSHIRE", "West Yorkshire", HelplineRegion.ENGLAND, "Leeds, Bradford, Wakefield, Kirklees & Calderdale"),
    SOUTH_YORKSHIRE("SOUTH_YORKSHIRE", "South Yorkshire", HelplineRegion.ENGLAND, "Sheffield, Doncaster, Rotherham & Barnsley"),
    NORTH_YORKSHIRE("NORTH_YORKSHIRE", "North Yorkshire", HelplineRegion.ENGLAND, "York, Harrogate, Scarborough & Craven"),
    EAST_RIDING("EAST_RIDING", "East Riding of Yorkshire", HelplineRegion.ENGLAND, "Hull, Beverley & Bridlington"),
    MERSEYSIDE("MERSEYSIDE", "Merseyside", HelplineRegion.ENGLAND, "Liverpool, Wirral, Sefton, Knowsley & St Helens"),
    TYNE_AND_WEAR("TYNE_AND_WEAR", "Tyne & Wear", HelplineRegion.ENGLAND, "Newcastle, Sunderland, Gateshead & Tyneside"),
    KENT("KENT", "Kent", HelplineRegion.ENGLAND, "Maidstone, Canterbury, Medway, Ashford & Dover"),
    ESSEX("ESSEX", "Essex", HelplineRegion.ENGLAND, "Chelmsford, Southend, Colchester & Basildon"),
    SURREY("SURREY", "Surrey", HelplineRegion.ENGLAND, "Guildford, Woking, Epsom & Reigate"),
    HAMPSHIRE("HAMPSHIRE", "Hampshire", HelplineRegion.ENGLAND, "Southampton, Portsmouth, Winchester & Basingstoke"),
    ISLE_OF_WIGHT("ISLE_OF_WIGHT", "Isle of Wight", HelplineRegion.ENGLAND, "Newport, Ryde & Cowes"),
    LANCASHIRE("LANCASHIRE", "Lancashire", HelplineRegion.ENGLAND, "Preston, Blackpool, Blackburn, Lancaster & Burnley"),
    DEVON("DEVON", "Devon", HelplineRegion.ENGLAND, "Exeter, Plymouth, Torbay & North Devon"),
    CORNWALL("CORNWALL", "Cornwall", HelplineRegion.ENGLAND, "Truro, Falmouth, Penzance & St Austell"),
    NORFOLK("NORFOLK", "Norfolk", HelplineRegion.ENGLAND, "Norwich, Great Yarmouth & King's Lynn"),
    SUFFOLK("SUFFOLK", "Suffolk", HelplineRegion.ENGLAND, "Ipswich, Bury St Edmunds & Lowestoft"),
    CAMBRIDGESHIRE("CAMBRIDGESHIRE", "Cambridgeshire", HelplineRegion.ENGLAND, "Cambridge, Peterborough & Ely"),
    OXFORDSHIRE("OXFORDSHIRE", "Oxfordshire", HelplineRegion.ENGLAND, "Oxford, Banbury, Abingdon & Witney"),
    BERKSHIRE("BERKSHIRE", "Berkshire", HelplineRegion.ENGLAND, "Reading, Slough, Windsor & Bracknell"),
    BUCKINGHAMSHIRE("BUCKINGHAMSHIRE", "Buckinghamshire", HelplineRegion.ENGLAND, "Milton Keynes, Aylesbury & High Wycombe"),
    HERTFORDSHIRE("HERTFORDSHIRE", "Hertfordshire", HelplineRegion.ENGLAND, "Watford, St Albans, Stevenage & Hemel Hempstead"),
    BEDFORDSHIRE("BEDFORDSHIRE", "Bedfordshire", HelplineRegion.ENGLAND, "Bedford, Luton & Dunstable"),
    EAST_SUSSEX("EAST_SUSSEX", "East Sussex", HelplineRegion.ENGLAND, "Brighton & Hove, Eastbourne & Hastings"),
    WEST_SUSSEX("WEST_SUSSEX", "West Sussex", HelplineRegion.ENGLAND, "Crawley, Worthing, Chichester & Horsham"),
    BRISTOL("BRISTOL", "Bristol", HelplineRegion.ENGLAND, "City of Bristol"),
    SOMERSET("SOMERSET", "Somerset", HelplineRegion.ENGLAND, "Bath, Taunton, Yeovil & Weston-super-Mare"),
    GLOUCESTERSHIRE("GLOUCESTERSHIRE", "Gloucestershire", HelplineRegion.ENGLAND, "Gloucester, Cheltenham & Stroud"),
    WILTSHIRE("WILTSHIRE", "Wiltshire", HelplineRegion.ENGLAND, "Swindon, Salisbury & Trowbridge"),
    DORSET("DORSET", "Dorset", HelplineRegion.ENGLAND, "Bournemouth, Poole, Dorchester & Weymouth"),
    CHESHIRE("CHESHIRE", "Cheshire", HelplineRegion.ENGLAND, "Chester, Warrington, Crewe & Macclesfield"),
    DERBYSHIRE("DERBYSHIRE", "Derbyshire", HelplineRegion.ENGLAND, "Derby, Chesterfield & Peak District"),
    NOTTINGHAMSHIRE("NOTTINGHAMSHIRE", "Nottinghamshire", HelplineRegion.ENGLAND, "Nottingham, Mansfield & Newark"),
    LEICESTERSHIRE("LEICESTERSHIRE", "Leicestershire", HelplineRegion.ENGLAND, "Leicester, Loughborough & Hinckley"),
    RUTLAND("RUTLAND", "Rutland", HelplineRegion.ENGLAND, "Oakham & Uppingham"),
    LINCOLNSHIRE("LINCOLNSHIRE", "Lincolnshire", HelplineRegion.ENGLAND, "Lincoln, Boston, Grantham & Scunthorpe"),
    NORTHAMPTONSHIRE("NORTHAMPTONSHIRE", "Northamptonshire", HelplineRegion.ENGLAND, "Northampton, Kettering & Corby"),
    WARWICKSHIRE("WARWICKSHIRE", "Warwickshire", HelplineRegion.ENGLAND, "Warwick, Leamington Spa, Nuneaton & Rugby"),
    WORCESTERSHIRE("WORCESTERSHIRE", "Worcestershire", HelplineRegion.ENGLAND, "Worcester, Redditch & Kidderminster"),
    STAFFORDSHIRE("STAFFORDSHIRE", "Staffordshire", HelplineRegion.ENGLAND, "Stoke-on-Trent, Stafford, Tamworth & Burton"),
    SHROPSHIRE("SHROPSHIRE", "Shropshire", HelplineRegion.ENGLAND, "Shrewsbury, Telford & Oswestry"),
    HEREFORDSHIRE("HEREFORDSHIRE", "Herefordshire", HelplineRegion.ENGLAND, "Hereford, Ross-on-Wye & Leominster"),
    CUMBRIA("CUMBRIA", "Cumbria", HelplineRegion.ENGLAND, "Carlisle, Barrow-in-Furness, Kendal & Lake District"),
    COUNTY_DURHAM("COUNTY_DURHAM", "County Durham", HelplineRegion.ENGLAND, "Durham, Darlington, Stockton & Hartlepool"),
    NORTHUMBERLAND("NORTHUMBERLAND", "Northumberland", HelplineRegion.ENGLAND, "Alnwick, Hexham, Morpeth & Berwick"),

    // ==================== SCOTLAND (Counties & Regions) ====================
    GLASGOW("GLASGOW", "Glasgow & Strathclyde", HelplineRegion.SCOTLAND, "Glasgow, Lanarkshire, Renfrewshire & Dunbartonshire"),
    EDINBURGH_LOTHIANS("EDINBURGH_LOTHIANS", "Edinburgh & Lothians", HelplineRegion.SCOTLAND, "Edinburgh, Midlothian, East & West Lothian"),
    ABERDEEN_GRAMPIAN("ABERDEEN_GRAMPIAN", "Aberdeen & Grampian", HelplineRegion.SCOTLAND, "Aberdeen City, Aberdeenshire & Moray"),
    HIGHLANDS_ISLANDS("HIGHLANDS_ISLANDS", "Highlands & Islands", HelplineRegion.SCOTLAND, "Inverness, Highland, Orkney, Shetland & Western Isles"),
    TAYSIDE("TAYSIDE", "Dundee & Tayside", HelplineRegion.SCOTLAND, "Dundee, Angus & Perth and Kinross"),
    FIFE("FIFE", "Fife", HelplineRegion.SCOTLAND, "Dunfermline, Kirkcaldy & St Andrews"),
    FORTH_VALLEY("FORTH_VALLEY", "Stirling & Forth Valley", HelplineRegion.SCOTLAND, "Stirling, Falkirk & Clackmannanshire"),
    AYRSHIRE("AYRSHIRE", "Ayrshire & Arran", HelplineRegion.SCOTLAND, "Ayr, Kilmarnock & Irvine"),
    DUMFRIES_GALLOWAY("DUMFRIES_GALLOWAY", "Dumfries & Galloway", HelplineRegion.SCOTLAND, "Dumfries, Stranraer & Annan"),
    SCOTTISH_BORDERS("SCOTTISH_BORDERS", "Scottish Borders", HelplineRegion.SCOTLAND, "Galashiels, Hawick & Peebles"),

    // ==================== WALES (Counties & Regions) ====================
    CARDIFF_GLAMORGAN("CARDIFF_GLAMORGAN", "Cardiff & Vale", HelplineRegion.WALES, "Cardiff, Barry & Vale of Glamorgan"),
    SWANSEA_WEST("SWANSEA_WEST", "Swansea & Neath Port Talbot", HelplineRegion.WALES, "Swansea, Neath & Port Talbot"),
    SOUTH_WALES_VALLEYS("SOUTH_WALES_VALLEYS", "Mid Glamorgan & Valleys", HelplineRegion.WALES, "Rhondda Cynon Taf, Merthyr Tydfil & Bridgend"),
    GWENT("GWENT", "Newport & Gwent", HelplineRegion.WALES, "Newport, Monmouthshire, Torfaen, Blaenau Gwent & Caerphilly"),
    GWYNEDD_ANGLESEY("GWYNEDD_ANGLESEY", "Gwynedd & Anglesey", HelplineRegion.WALES, "Bangor, Caernarfon & Isle of Anglesey"),
    NORTH_EAST_WALES("NORTH_EAST_WALES", "Clwyd & North East Wales", HelplineRegion.WALES, "Wrexham, Flintshire, Denbighshire & Conwy"),
    CARMARTHEN_PEMBROKE("CARMARTHEN_PEMBROKE", "Dyfed & West Wales", HelplineRegion.WALES, "Carmarthenshire, Pembrokeshire & Ceredigion"),
    POWYS("POWYS", "Powys", HelplineRegion.WALES, "Newtown, Brecon & Welshpool"),

    // ==================== NORTHERN IRELAND (All 6 Counties) ====================
    ANTRIM("ANTRIM", "County Antrim", HelplineRegion.NORTHERN_IRELAND, "Belfast, Lisburn, Ballymena & Antrim"),
    DOWN("DOWN", "County Down", HelplineRegion.NORTHERN_IRELAND, "Bangor, Newry, Downpatrick & Newtownards"),
    ARMAGH("ARMAGH", "County Armagh", HelplineRegion.NORTHERN_IRELAND, "Armagh, Craigavon, Portadown & Lurgan"),
    DERRY_LONDONDERRY("DERRY_LONDONDERRY", "County Londonderry / Derry", HelplineRegion.NORTHERN_IRELAND, "Derry/Londonderry, Coleraine & Limavady"),
    TYRONE("TYRONE", "County Tyrone", HelplineRegion.NORTHERN_IRELAND, "Omagh, Dungannon, Cookstown & Strabane"),
    FERMANAGH("FERMANAGH", "County Fermanagh", HelplineRegion.NORTHERN_IRELAND, "Enniskillen & Lisnaskea");

    companion object {
        fun fromCode(code: String?): UkCounty? =
            if (code == null) null else entries.firstOrNull { it.code == code }

        fun byNation(nation: HelplineRegion): List<UkCounty> =
            if (nation == HelplineRegion.UK_WIDE) entries.toList()
            else entries.filter { it.nation == nation }
    }
}
